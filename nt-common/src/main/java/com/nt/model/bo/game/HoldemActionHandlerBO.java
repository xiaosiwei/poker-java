package com.nt.model.bo.game;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.model.bo.game.holdem.*;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.service.GamingDataService;
import com.nt.service.impl.GamingDataServiceImpl;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Slf4j
public class HoldemActionHandlerBO extends ActionHandlerBO {

    //需要从 tableDO 里面序列化出来
    private HoldemTableBO tableBO;

    //需要从 tableRuleDO 里面序列化出来
    private HoldemTableRuleBO tableRuleBO;

    //需要从 gameDO 里面序列化出来
    private HoldemGameBO gameBO;

    //需要从 playerList 里面筛选出来
    private PlayerDO playerDO;

    //需要从 relationList 里面筛选出来
    private GamePlayerRelationDO relationDO;

    //需要从 relationBO 里面序列化出来
    private HoldemGamePlayerBO playerBO;

    //运行时产生的数据，无需进行存储
    private HoldemActionRuntimeBO runningData;

    public void clearBiz() {
//        this.tableBO = null;
        this.tableRuleBO = null;
        this.gameBO = null;
        this.playerDO = null;
        this.relationDO = null;
        this.playerBO = null;
        this.runningData = null;
    }


    public List<GamePlayerRelationDO> activityRelationList() {
        return this.getRelationList().stream()
                .filter(relationDO -> !BizPlayerStatus.isFinalByCode(relationDO.getBizPlayerStatus()))
                .collect(Collectors.toList());
    }

    public void initCurPlayData(Long playerId) {
        this.playerDO = this.getPlayerList().stream().filter(play -> play.getId().equals(playerId))
                .findFirst().orElse(null);
        this.relationDO = this.getRelationList().stream().filter(rela -> rela.getPlayerId().equals(playerId))
                .findFirst().orElse(null);
        if (null != relationDO) {
            this.playerBO = JSON.parseObject(this.relationDO.getBizValue(), HoldemGamePlayerBO.class);
        }
    }

    public void calculateRewardPool() {
        // 先刷新playerBO的数据到relationDO
        if(null != this.getPlayerBO()) {
            this.getRelationDO().setBizValue(JSON.toJSONString(this.getPlayerBO()));
        }
        // 玩家本局对局结算情况
        List<HoldemGamePlayerResBO> playerResList = calculate(this.getRelationList());
        // 过滤掉0注
        playerResList = playerResList.stream().filter(res -> res.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
        List<HoldemRewardPoolBO> resList = new ArrayList<>();
        HoldemRewardPoolBO pre = null;

        while (true) {
            HoldemRewardPoolBO rewardPoolBO = calculateRewardPool(playerResList);
            if (null == rewardPoolBO) {
                break;
            }
            if (null == pre) {
                pre = rewardPoolBO;
            } else {
                if (pre.getPlayerIds().isEmpty() || pre.equalPlayerIds(rewardPoolBO)) {
                    //前一个奖池比拼玩家为0 || 两个奖池比拼玩家相同，则合并
                    rewardPoolBO.merge(pre);
                    resList.remove(pre);
                    pre = rewardPoolBO;
                }
            }
            resList.add(rewardPoolBO);
        }

        int poolNo = 0;
        for (HoldemRewardPoolBO poolBO : resList) {
            poolBO.setPoolNo(++poolNo);
        }
        //更新奖池
        this.gameBO.setRewardPoolList(resList);
    }

    private static List<HoldemGamePlayerResBO> calculate(List<GamePlayerRelationDO> boList) {
        if (CollectionUtils.isNotEmpty(boList)) {
            List<HoldemGamePlayerResBO> playerResBOS = boList.stream().map(relationBO -> {
                HoldemGamePlayerBO playerBO = JSON.parseObject(relationBO.getBizValue(), HoldemGamePlayerBO.class);
                log.info("cal reward pool -> cal plaResList, playerBo={}", JSON.toJSONString(playerBO));
                HoldemGamePlayerResBO resBO = new HoldemGamePlayerResBO();
                resBO.setPlayerId(relationBO.getPlayerId());
                resBO.setAmount(playerBO.getCurrentBet());
                resBO.setIsFold(BizPlayerStatus.FOLD.equalByCode(relationBO.getBizPlayerStatus()));
                log.info("cal reward pool -> cal plaResList, resBo={}", JSON.toJSONString(resBO));
                return resBO;
            }).collect(Collectors.toList());
            log.info("cal reward pool -> cal plaResList, relationList={}, resList={}", JSON.toJSONString(boList), JSON.toJSONString(playerResBOS));
            return playerResBOS;
        }
        return new ArrayList<>();
    }

    private static HoldemRewardPoolBO calculateRewardPool(List<HoldemGamePlayerResBO> playerResList) {
        //剔除所有余额为0的
        playerResList.removeAll(playerResList.stream().filter(playerRes -> BigDecimal.ZERO.compareTo(playerRes.getAmount()) >= 0)
                .collect(Collectors.toList()));
        //只处理金额大于0的数据
        if (playerResList.isEmpty()) { //已经处理完成
            return null;
        }
        HoldemRewardPoolBO poolBO = new HoldemRewardPoolBO();
        //金额从小到大排序
        playerResList.sort(Comparator.comparing(HoldemGamePlayerResBO::getAmount));
        BigDecimal avgAmount = playerResList.get(0).getAmount();
        log.info("cal reward pool -> begin cal pool, curAvgAmount={}", avgAmount);
        for (HoldemGamePlayerResBO playerRes : playerResList) {
            if (!playerRes.getIsFold()) { //玩家没有弃牌
                poolBO.getPlayerIds().add(playerRes.getPlayerId());
            }
            //更新奖池金额
            poolBO.setAmount(poolBO.getAmount().add(avgAmount));
            //更新玩家在该池子的金额
            HoldemRewardPoolBO.PlayerBet playerBet = poolBO.getPlayerBet(playerRes.getPlayerId());
            if (null == playerBet) {
                poolBO.getPlayerBetList().add(new HoldemRewardPoolBO.PlayerBet(playerRes.getPlayerId(), avgAmount));
            } else {
                playerBet.setAmount(playerBet.getAmount().add(avgAmount));
            }
            //玩家原始统计数据金额
            playerRes.setAmount(playerRes.getAmount().subtract(avgAmount));
        }
        return poolBO;
    }

}
