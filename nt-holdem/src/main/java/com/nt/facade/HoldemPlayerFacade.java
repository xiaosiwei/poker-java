package com.nt.facade;

import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.TableInfoReqVO;
import com.nt.model.res.Holdem.HoldemGameStageVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemReadyResVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AssertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class HoldemPlayerFacade {
    @Resource
    private GameRepository gameRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;
    @Resource
    private WssFacade wssFacade;
    @Resource
    private HoldemPlayerReadyCache playerReadyCache;
    @Resource
    private RedisLock redisLock;

    public HoldemWssMsgVO playerAction(Long userId, PlayerActionReqVO request) {
        AssertUtils.notNull(request.getGameId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        GameDO gameDO = gameRepository.getById(request.getGameId());
        PlayerDO playerDO = playerRepository.getOneByUserIdAndGameId(userId, gameDO.getId());
        HoldemPlayerAction playerAction = HoldemPlayerAction.byCode(request.getPlayerAction());

        //获取所有桌子上的player
        List<HoldemPlayerResVO> playerList = holdemPlayerProcessor.listPlayerResByTableId(playerDO.getTableId());

        HoldemGameStageVO msgVO = null;
        switch (playerAction) {
            case CHECK:
                msgVO = holdemPlayerProcessor.check(playerDO.getId());
                break;
            case FOLD:
                msgVO = holdemPlayerProcessor.fold(playerDO.getId());
                break;
            case CALL:
            case RAISE:
            case ALL_IN:
                msgVO = holdemPlayerProcessor.bet(playerDO, gameDO, request.getAmount(), playerAction);
        }

        if (null != msgVO) {
            if (CollectionUtils.isNotEmpty(playerList)) {
                wssFacade.send4Holdem(gameDO.getTableId(), playerList, msgVO);
            }
            //发送离场消息
            if (CollectionUtils.isNotEmpty(msgVO.getLeaveMsgList())) {
                for (HoldemWssMsgVO leaveMsg : msgVO.getLeaveMsgList()) {
                    wssFacade.send4Holdem(gameDO.getTableId(), playerList, leaveMsg);
                }
            }
        }
        return msgVO;
    }

    public HoldemReadyResVO ready(Long userId, TableInfoReqVO request) {
        HoldemReadyResVO resVO = new HoldemReadyResVO();
        Long tableId = request.getTableId();
        PlayerDO playerDO = playerRepository.getByUserIdAndTableId(userId, tableId);
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId, 3, 3)) {
            if (!lock.getSuccess()) {
                log.warn("加入游戏，加入失败，未成功获取到分布式锁!!!");
                return resVO;
            }
            HoldemPlayerReadyDTO readyDTO = playerReadyCache.get(tableId.toString());
            if (readyDTO == null) {
                readyDTO = new HoldemPlayerReadyDTO(tableId);
            }
            readyDTO.getPlayerIds().add(playerDO.getId());
            playerReadyCache.put(tableId.toString(), readyDTO);
            long sitNum = playerRepository.countByStatus(tableId, PlayerStatus.SIT_DOWN.getCode());
            if (readyDTO.getPlayerIds().size() == sitNum) {
                // TODO: 2024/6/17 start GAME
            }
        } catch (Throwable t) {
            log.error("未知异常", t);
            return resVO;
        }
        return null;
    }
}
