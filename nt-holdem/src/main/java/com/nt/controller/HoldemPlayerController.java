package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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

    @PostMapping("/action")
    @ApiOperation(value = "用户行为")
    @AuthRequired(userTypes = {UserTypeEnum.NORMAL})
    public Boolean playerAction(@RequestBody PlayerActionReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        return playerFacade.playerAction(userDO.getId(), request);
    }
}
