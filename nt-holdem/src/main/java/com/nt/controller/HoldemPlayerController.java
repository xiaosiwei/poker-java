package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.facade.TableFacade;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.helper.processor.HoldemTableProcessor;
import com.nt.model.req.game.BuyInCreateReqVO;
import com.nt.model.req.game.TableInfoReqVO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.res.Holdem.HoldemTableInfoResVO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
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
    private HoldemTableProcessor tableProcessor;

    @Resource
    private HoldemPlayerProcessor playerProcessor;

    @Resource
    private TableFacade tableFacade;

    @PostMapping("/action")
    @ApiOperation(value = "用户行为-对局行为")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public Boolean playerAction(@RequestBody PlayerActionReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        return playerFacade.playerAction(userDO.getId(), request);
    }

    @PostMapping("/view")
    @ApiOperation(value = "用户行为-观战")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public HoldemTableInfoResVO view(@RequestBody TableInfoReqVO request) {
        return this.tableInfo(request);
    }

    @PostMapping("/table/buyIn")
    @ApiOperation(value = "用户行为-坐下")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public void buyIn(@RequestBody BuyInCreateReqVO request) {
        tableFacade.buyIn(request);
    }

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

}
