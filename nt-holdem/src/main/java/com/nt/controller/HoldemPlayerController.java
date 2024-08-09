package com.nt.controller;

import com.google.common.collect.Lists;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.facade.HoldemPlayerFastFacade;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.helper.processor.HoldemTableProcessor;
import com.nt.model.req.game.*;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.HandEvaluator;
import com.nt.utils.PokerHand;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/holdem/player")
@Api(value = "Player相关接口", tags = "Holdem")
public class HoldemPlayerController {
    @Resource
    private HoldemPlayerFacade playerFacade;

    @Resource
    private HoldemPlayerFastFacade playerQuickFacade;

    @Resource
    private HoldemTableProcessor tableProcessor;
    @Resource
    private HoldemPlayerProcessor playerProcessor;

    @PostMapping("/ready")
    @ApiOperation(value = "用户行为-就绪请求开始游戏")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public HoldemReadyResVO ready(@RequestBody TableInfoReqVO request) {
//        return playerFacade.ready(ServletUtils.getUserLogin(), request);
        return new HoldemReadyResVO(true, false);
    }

    @PostMapping("/table/buyIn/fast")
    @ApiOperation(value = "用户行为-坐下(快速场)")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public JoinResVO buyInFast(@RequestBody FastBuyInReqVO reqVO) {
        return playerQuickFacade.buyInFast(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/action")
    @ApiOperation(value = "用户行为-对局行为")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public HoldemWssMsgVO playerAction(@RequestBody PlayerActionReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        return playerFacade.playerAction(userDO.getId(), request, false);
    }

    @PostMapping("/table/standUp")
    @ApiOperation(value = "用户行为-保位离桌")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public Boolean standUp(@RequestBody TableInfoReqVO reqVO) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        return playerFacade.standUp(userDO.getId(), reqVO.getTableId(), false);
    }

    @PostMapping("/table/sitDown")
    @ApiOperation(value = "用户行为-坐下（去除保位离桌）")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public HoldemReadyResVO sitDown(@RequestBody TableInfoReqVO reqVO) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        return playerFacade.sitDown(userDO.getId(), reqVO.getTableId());
    }

    @PostMapping("/buyIncr")
    @ApiOperation(value = "用户行为-购买保险")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public BuyIncrResVO buyIncr(@RequestBody BuyIncrReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        return playerFacade.buyIncr(userDO.getId(), request, false);
    }

    @PostMapping("/view")
    @ApiOperation(value = "用户行为-观战")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public JoinResVO view(@RequestBody TableInfoReqVO request) {
        return playerFacade.view(ServletUtils.getUserLogin(), request);
    }

    @PostMapping("/table/buyIn")
    @ApiOperation(value = "用户行为-坐下")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public JoinResVO buyIn(@RequestBody BuyInReqVO request) {
        CreateTableReqVO reqVO = new CreateTableReqVO();
        BeanUtils.copyProperties(request, reqVO);
        return playerFacade.buyIn(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/table/changeSeat")
    @ApiOperation(value = "用户行为-换座")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public void changeSeat(@RequestBody ChangeSeatReqVO reqVO) {
        playerFacade.changeSeat(ServletUtils.getUserLogin(), reqVO);
    }


    @PostMapping("/table/leave")
    @ApiOperation(value = "用户行为-离开: true=完成退场直接退出桌子页面，false=等待wss消息之后离场")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public Boolean leaveTable(@RequestBody TableActionReqVO reqVO) {
        return playerFacade.leaveTable(ServletUtils.getUserLogin().getId(), reqVO.getTableId(), null);
    }

//    @PostMapping("/table/create")
//    @ApiOperation(value = "用户行为-创建桌子")
//    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
//    public JoinResVO createTable(@RequestBody CreateTableReqVO request) {
//        return playerFacade.buyIn(ServletUtils.getUserLogin(), request);
//    }

//    @PostMapping("/table/buyInWithPwd")
//    @ApiOperation(value = "用户行为-通过密码加入对局")
//    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
//    public JoinResVO buyInWithPwd(@RequestBody PwdBuyInReqVO request) {
//        CreateTableReqVO reqVO = new CreateTableReqVO();
//        BeanUtils.copyProperties(request, reqVO);
//        return playerFacade.buyIn(ServletUtils.getUserLogin(), reqVO);
//    }

    @PostMapping("/tableInfo")
    @ApiOperation(value = "用户行为-桌子信息")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public HoldemTableInfoResVO tableInfo(@RequestBody TableInfoReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        HoldemTableInfoResVO commonRes = tableProcessor.buildTableRes(request.getTableId());
        if (CollectionUtils.isNotEmpty(commonRes.getPlayers())) {
            //隐藏其他玩家手牌
            playerProcessor.maskPlayerCards(commonRes.getPlayers(), userDO.getId());
        }
        return commonRes;
    }

    @PostMapping("/alreadyJoinTableId")
    @ApiOperation(value = "查看用户是否存在已经加入的桌子,若存在，则直接跳转到对应桌子")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public JoinResVO alreadyJoinTableId() {
        return playerFacade.alreadyJoinTableId(ServletUtils.getUserLogin());
    }

    @PostMapping("/cal/cardRank")
    @ApiOperation(value = "计算牌型")
    public PokerHand calcPokerHand(@RequestBody CalCardRankVO rankVO) {
        if (CollectionUtils.isEmpty(rankVO.getHandCards())) {
            return new PokerHand(Lists.newArrayList(), null);
        }

        HandEvaluator evaluator = new HandEvaluator();
        PokerHand pokerHand = evaluator.evaluateHand(rankVO.getHandCards(), rankVO.getCommunityCards());
        return pokerHand;
    }

}
