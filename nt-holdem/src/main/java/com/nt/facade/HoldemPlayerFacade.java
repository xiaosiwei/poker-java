package com.nt.facade;

import com.nt.common.enums.beehive.MsgTypeEnum;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.res.Holdem.HoldemGameStageVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.BeehiveUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HoldemPlayerFacade {
    @Resource
    private GameRepository gameRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;

    public HoldemWssMsgVO playerAction(Long userId, PlayerActionReqVO request) {
        AssertUtils.notNull(request.getGameId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        GameDO gameDO = gameRepository.getById(request.getGameId());
        PlayerDO playerDO = playerRepository.getOneByUserIdAndGameId(userId, gameDO.getId());
        HoldemPlayerAction playerAction = HoldemPlayerAction.byCode(request.getPlayerAction());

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
            List<HoldemPlayerResVO> playerList = holdemPlayerProcessor.listPlayerResByGameId(gameDO.getId());
            if (CollectionUtils.isNotEmpty(playerList)) {
                SendMessageReqVO reqVO = new SendMessageReqVO();
                reqVO.setTableId(gameDO.getTableId());
                reqVO.setMsgType(MsgTypeEnum.GAME_HOLDEM);
                reqVO.setBody(msgVO);
                List<Long> toUserIds = playerList.stream().map(HoldemPlayerResVO::getUserId).collect(Collectors.toList());
                //发起者不用进行发送
                toUserIds.remove(playerDO.getUserId());
                reqVO.setToUserIds(toUserIds);
                BeehiveUtils.sendMsg(reqVO);
            }
            //发送离场消息
            if (CollectionUtils.isNotEmpty(msgVO.getLeaveMsgList())) {
                for (SendMessageReqVO leaveMsg : msgVO.getLeaveMsgList()) {
                    BeehiveUtils.sendMsg(leaveMsg);
                }
            }
        }
        return msgVO;
    }
}
