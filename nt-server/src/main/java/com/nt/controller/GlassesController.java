package com.nt.controller;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.res.GlassesResVO;
import com.nt.repository.galsses.GlassesRepository;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.GamingDataService;
import com.nt.utils.HandEvaluator;
import com.nt.utils.PokerHand;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/7/11
 **/
@Slf4j
@RestController
@RequestMapping("/api/glasses")
public class GlassesController {

    @Resource
    private GamingDataService gamingDataService;

    @Resource
    private GlassesRepository glassesRepository;

    @Resource
    private AppUserRepository userRepository;

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private GameRepository gameRepository;

    @GetMapping("/look/{userId}/{secret}")
    @ApiOperation(value = "look")
    public GlassesResVO look(@PathVariable Long userId, @PathVariable String secret) {
        if (glassesRepository.check(userId, secret)) {
            PlayerDO playerDO = playerRepository.getByUserId(userId);

            GameDO gameDO = gameRepository.getLastByTableId(playerDO.getTableId());

            if (null == gameDO) {
                return new GlassesResVO();
            }
            HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(gameDO.getId(), playerDO.getId());
            if (null == handlerBO) {
                return new GlassesResVO();
            }

            HandEvaluator evaluator = new HandEvaluator();

            List<Card> commCards = this.fullCommCards(handlerBO);

            List<GlassesResVO.Player> players = new ArrayList<>();

            GlassesResVO resVO = new GlassesResVO();

            for (GamePlayerRelationDO relationDO : handlerBO.getRelationList()) {
                GlassesResVO.Player player = new GlassesResVO.Player();
                player.setSeatNo(relationDO.getSeatNo());
                player.setRank(0);
                player.setAllIn(BizPlayerStatus.ALL_IN.equalByCode(relationDO.getBizPlayerStatus()));
                player.setFold(BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus()));
                HoldemGamePlayerBO playerBO = JSON.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
                PokerHand maxHand = evaluator.evaluateHand(playerBO.getHoldCards(), commCards);
                player.setFinalCards(maxHand.getCards());
                player.setYou(relationDO.getUserId().equals(userId));
                players.add(player);
            }
            //排列
            Collections.reverse(players);
            int x = 1;
            for (GlassesResVO.Player player : players) {
                player.setRank(x++);
            }
            resVO.setPlayers(players);
            return resVO;
        } else {
            return new GlassesResVO();
        }
    }

    private List<Card> fullCommCards(HoldemActionHandlerBO handlerBO) {
        List<Card> communityCards = handlerBO.getGameBO().getCommunityCards();
        if (CollectionUtils.isEmpty(communityCards) || communityCards.size() < 5) {
            int needAdd = communityCards == null ? 5 : (5 - communityCards.size());
            for (int i = 0; i < needAdd; i++) {
                communityCards.add(handlerBO.getGameBO().getDeck().get(i));
            }
        }
        return communityCards;
    }

    @GetMapping("/request/{userId}/{minutes}")
    @ApiOperation(value = "request")
    public String request(@PathVariable Long userId, @PathVariable Integer minutes) {
        AppUserDO userDO = userRepository.getById(userId);
        if (null == userDO) {
            return "invalid user id";
        }
        return glassesRepository.addMinutes(userDO.getId(), LocalDateTime.now().plusMinutes(minutes));
    }

    @GetMapping("/kill/{userId}")
    @ApiOperation(value = "kill")
    public void kill(@PathVariable Long userId) {
        glassesRepository.removeByUserId(userId);
    }

}
