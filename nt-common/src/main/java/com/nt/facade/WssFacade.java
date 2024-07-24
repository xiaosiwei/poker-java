package com.nt.facade;

import com.nt.common.enums.beehive.MsgTypeEnum;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.req.beehive.TableSerialNoReqVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.BeehiveUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/6/17
 **/
@Component
public class WssFacade {
    @Resource
    private HoldemPlayerProcessor playerProcessor;

    @Value("${newtoken.beehive.host:http://127.0.0.1:8761}")
    private String host;

    public void send4HoldemWithExtUsers(Long tableId, List<Long> extUserIds, HoldemWssMsgVO message) {
        List<PlayerDO> playerList = playerProcessor.listAllByTableId(tableId);
        this.send4Holdem(tableId, playerList, extUserIds, message);
    }

    public void send4HoldemByTableId(Long tableId, HoldemWssMsgVO message) {
        List<PlayerDO> playerList = playerProcessor.listAllByTableId(tableId);
        this.send4Holdem(tableId, playerList, null, message);
    }

    public void send4Holdem(Long tableId, List<PlayerDO> playerList, List<Long> extUserIds, HoldemWssMsgVO message) {
        if (CollectionUtils.isNotEmpty(playerList) || CollectionUtils.isNotEmpty(extUserIds)) {
            SendMessageReqVO reqVO = new SendMessageReqVO();
            reqVO.setTableId(tableId);
            reqVO.setMsgType(MsgTypeEnum.GAME_HOLDEM);
            reqVO.setBody(message);

            Set<Long> toUserIds = new HashSet<>();
            if (CollectionUtils.isNotEmpty(playerList)) {
                toUserIds.addAll(playerList.stream().map(PlayerDO::getUserId).collect(Collectors.toList()));
            }
            if (CollectionUtils.isNotEmpty(extUserIds)) {
                toUserIds.addAll(extUserIds);
            }
            reqVO.setToUserIds(new ArrayList<>(toUserIds));
            BeehiveUtils.sendMsg(host, reqVO);
        }
    }

    public void send4Holdem(Long tableId, Long toUserId, HoldemWssMsgVO message) {
        SendMessageReqVO reqVO = new SendMessageReqVO();
        reqVO.setTableId(tableId);
        reqVO.setMsgType(MsgTypeEnum.GAME_HOLDEM);
        reqVO.setBody(message);
        reqVO.setToUserIds(Collections.singletonList(toUserId));
        BeehiveUtils.sendMsg(host, reqVO);
    }

    public Long getSerialNo(Long tableId){
        return BeehiveUtils.getTableSerialNo(host, TableSerialNoReqVO.builder().tableId(tableId).build());
    }

}
