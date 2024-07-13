package com.nt.controller;

import com.nt.common.filter.AuthRequired;
import com.nt.facade.PlayerFacade;
import com.nt.model.req.game.holdem.HoldemStatReqVO;
import com.nt.model.res.Holdem.HoldemStatResVO;
import com.nt.model.res.PlayerInfoVO;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/player")
@Api(value = "游戏玩家相关接口", tags = "Player")
public class PlayerController {
    @Resource
    private PlayerFacade playerFacade;

    @PostMapping("/social/infos")
    @ApiOperation(value = "根据PlayerIds获取玩家社交信息(昵称、头像、性别)")
    @AuthRequired
    public List<PlayerInfoVO> socialInfos(@RequestBody List<Long> playerIds){
        return playerFacade.getPlayerSocialInfos(playerIds);
    }
}
