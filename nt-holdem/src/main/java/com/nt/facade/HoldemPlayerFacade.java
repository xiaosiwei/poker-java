package com.nt.facade;

import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.processor.HoldemPlayerProcessor;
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

    public HoldemReadyResVO ready(Long id, TableInfoReqVO request) {
        // TODO: 2024/6/17 待实现
        return null;
    }
}
