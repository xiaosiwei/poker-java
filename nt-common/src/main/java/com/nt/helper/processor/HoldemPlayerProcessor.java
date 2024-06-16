package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.HoldemWssType;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.PlayerActionHelper;
import com.nt.model.bo.game.holdem.*;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.model.res.Holdem.HoldemWssGameActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class HoldemPlayerProcessor implements IPlayerProcessor {
    @Resource
    private TableRepository tableRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private GameRepository gameRepository;
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private HoldemGameProcessor holdemGameProcessor;
    @Resource
    private PlayerActionHelper playerActionHelper;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public PlayerDO initBizValue(PlayerDO playerDO, TableDO tableDO) {
        HoldemPlayerBO playerBO = new HoldemPlayerBO();
        playerBO.setHoldCards(null);
        playerBO.setFolded(0);
        playerBO.setHasAllIn(0);
        playerBO.setCurrentBet(BigDecimal.ZERO);

        playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));
        return playerDO;
    }

    public List<HoldemPlayerResVO> maskPlayerCards(List<HoldemPlayerResVO> players, Long userId) {
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        if (CollectionUtils.isEmpty(players)) {
            return result;
        }

        for (HoldemPlayerResVO player : players) {
            if (!userId.equals(player.getUserId())) {
                player.setHoldCards(Lists.newArrayList());
            }
            result.add(player);
        }

        return result;
    }

    public List<HoldemPlayerResVO> buildPlayerResList(Long gameId) {
        List<PlayerDO> playerDOS = playerRepository.listOnlineByTableId(gameId);
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        for (PlayerDO playerDO : playerDOS) {
            HoldemPlayerResVO resVO = new HoldemPlayerResVO();
            BeanUtils.copyProperties(playerDO, resVO);
            HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);
            resVO.setFolded(playerBO.getFolded());
            resVO.setHasAllIn(playerBO.getHasAllIn());
            resVO.setHoldCards(playerBO.getHoldCards());
            resVO.setCurrentBet(playerBO.getCurrentBet());
            result.add(resVO);
        }

        return result;
    }

    /**
     * 初始化游戏玩家，返回影响的 gameBO
     * 1. gameId
     * 2. 下前注
     * 3. 下小盲，下大盲
     * 4. TODO: 硬下枪口
     *
     * @param newGame
     * @param playerDOS
     * @param tableRuleResVO
     * @param gameBO
     */
    public void initGamePlayers(GameDO newGame, List<PlayerDO> playerDOS,
                                HoldemTableRuleResVO tableRuleResVO, HoldemGameBO gameBO) {
        // 全部置为游戏中
        for (PlayerDO playerDO : playerDOS) {
            playerDO.setGameId(newGame.getId());
            playerDO.setStatus(PlayerStatus.ONLINE.getCode());

            HoldemPlayerBO playerBO = new HoldemPlayerBO();
            playerBO.setCurrentBet(BigDecimal.ZERO);
            playerBO.setFolded(0);
            playerBO.setHasAllIn(0);
            playerBO.setHoldCards(Lists.newArrayList());

            playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));
        }
        playerRepository.updateBatchById(playerDOS);

        // 前注
        if (BigDecimal.ZERO.compareTo(tableRuleResVO.getAnte()) < 0) {
            for (PlayerDO playerDO : playerDOS) {
                bet(playerDO, newGame, null, HoldemPlayerAction.ANTE);
            }
        }

        // 小盲，这里只能按顺序，所以多个for
        for (PlayerDO playerDO : playerDOS) {
            if (gameBO.getSmallBlindPosition().equals(playerDO.getSeatNo())) {
                bet(playerDO, newGame, null, HoldemPlayerAction.BET_SMALL_BLIND);
                break;
            }
        }

        // 大盲
        for (PlayerDO playerDO : playerDOS) {
            if (gameBO.getBigBlindPosition().equals(playerDO.getSeatNo())) {
                bet(playerDO, newGame, null, HoldemPlayerAction.BET_BIG_BLIND);
                break;
            }
        }
    }

    /**
     * CHECK操作
     *
     * @param playerId
     */
    public HoldemWssMsgVO check(Long playerId) {
        // 判断是否可以 check
        PlayerDO playerDO = playerRepository.getById(playerId);
        HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);

        GameDO gameDO = gameRepository.getById(playerDO.getGameId());
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(playerDO.getTableId());
        // 判断是否可以check
        if (!betCheck(playerDO, gameDO, tableRuleDO, null, HoldemPlayerAction.CHECK)) {
            return null;
        }
        // 如果小于当前最大下注，则不能 CHECK
        if (playerBO.getCurrentBet().compareTo(gameBO.getCurrentBetAmount()) < 0) {
            return null;
        }
        return this.doUpdateDBAndNotify(gameDO, gameBO, playerDO, null, HoldemPlayerAction.CHECK);
    }

    /**
     * fold操作
     *
     * @param playerId
     */
    public HoldemWssMsgVO fold(Long playerId) {
        PlayerDO playerDO = playerRepository.getById(playerId);
        HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);

        GameDO gameDO = gameRepository.getById(playerDO.getGameId());

        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(playerDO.getTableId());
        if (!betCheck(playerDO, gameDO, tableRuleDO, null, HoldemPlayerAction.CHECK)) {
            return null;
        }
        playerActionHelper.createPlayerAction(playerId, BigDecimal.ZERO, null, HoldemPlayerAction.CHECK.getCode());
        // 更新player状态为fold
        playerBO.setFolded(1);
        playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));

        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        return this.doUpdateDBAndNotify(gameDO, gameBO, playerDO, null, HoldemPlayerAction.FOLD);
    }


    /**
     * 有比较多冗余IO，先这样写，后续再考虑优化
     * @param amount
     * @param playerAction
     * @return
     */
    @Transactional(rollbackFor = Throwable.class)
    public HoldemWssMsgVO bet(PlayerDO playerDO, GameDO gameDO, BigDecimal amount, HoldemPlayerAction playerAction) {
        HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(playerDO.getTableId());
        HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
        switch (playerAction) {
            case ANTE:
                amount = tableRuleBO.getAnte();
                break;
            case BET_SMALL_BLIND:
                amount = tableRuleBO.getSmallBlindAmount();
                break;
            case BET_BIG_BLIND:
                amount = tableRuleBO.getBigBlindAmount();
                break;
            case CALL:
                amount = gameBO.getCurrentBetAmount().subtract(playerBO.getCurrentBet());
                break;
            case ALL_IN:
                amount = playerDO.getChipAmount();
                playerBO.setHasAllIn(1); //用户ALL-IN
                break;
        }
        if (!betCheck(playerDO, gameDO, tableRuleDO, amount, playerAction)) {
            return null;
        }
        //更新奖池金额
        if (Objects.nonNull(amount)) {
            gameBO.setPot(gameBO.getPot().add(amount));
        }
        //下轮结束座位转移到当前加注者
        if (HoldemPlayerAction.RAISE.equals(playerAction)) {
            gameBO.setNextRoundStartSeatNo(playerDO.getSeatNo());
        }
        // 更新 player相关数据
        AssertUtils.isTrue(playerDO.getChipAmount().compareTo(amount) > 0, IResponseStatusMsg.APIEnum.BET_ERROR);
        playerBO.setCurrentBet(playerBO.getCurrentBet().add(amount));
        playerDO.setChipAmount(playerDO.getChipAmount().subtract(amount));
        playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));

        return this.doUpdateDBAndNotify(gameDO, gameBO, playerDO, amount, playerAction);
    }

    private HoldemWssMsgVO doUpdateDBAndNotify(GameDO gameDO, HoldemGameBO gameBO, PlayerDO playerDO, BigDecimal amount,
                                     HoldemPlayerAction playerAction) {
        // 轮次翻转｜结束游戏｜结算
        HoldemWssMsgVO wssMsgVO = holdemGameProcessor.advanceGameStage(playerDO, gameDO, gameBO);
        //本次action所产生的消息内容
        wssMsgVO.setGameAct(this.buildHoldemWssGameActionMsgVO(playerDO, amount, playerAction));

        gameDO.setBizValue(JSON.toJSONString(gameBO));
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            // 新增相应action
            playerActionHelper.createPlayerAction(playerDO.getId(), amount, null, playerAction.getCode());
            // 更新player
            playerRepository.updateById(playerDO);
            // 更新game
            gameRepository.updateById(gameDO);
        });
        return wssMsgVO;
    }

    private HoldemWssGameActionMsgVO buildHoldemWssGameActionMsgVO(PlayerDO playerDO, BigDecimal amount, HoldemPlayerAction playerAction) {
        HoldemWssGameActionMsgVO gameAct = new HoldemWssGameActionMsgVO();
        gameAct.setPlayerId(playerDO.getId());
        gameAct.setSeatNo(playerDO.getSeatNo());
        gameAct.setAct(playerAction.getCode());
        gameAct.setAmt(amount);
        gameAct.setAfterAmt(playerDO.getChipAmount());
        return gameAct;
    }

    /**
     * 1. 是否弃权
     * 2. 是否当前座位号
     * 3. amount是否足够
     * 3.1 当前最大注比较
     * 3.2 和规则比较
     * 3.3 和自己带入比较
     *
     * @param playerDO
     * @param gameDO
     * @param tableRuleDO
     * @param amount
     * @param playerAction
     * @return
     */
    private Boolean betCheck(PlayerDO playerDO, GameDO gameDO, TableRuleDO tableRuleDO, BigDecimal amount, HoldemPlayerAction playerAction) {
        HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);

        // 弃权
        if (BooleanUtils.toBoolean(playerBO.getFolded())) {
            return false;
        }
        // 不是当前可操作 (按座位号)
        if (playerDO.getSeatNo().equals(gameBO.getCurSeatNo())) {
            return false;
        }
        // 如果是check || fold，则返回真，则各自逻辑自己判断
        if (HoldemPlayerAction.CHECK.equals(playerAction) || HoldemPlayerAction.FOLD.equals(playerAction)) {
            return true;
        }

        // 如果是 all in，则永远为真
        if (HoldemPlayerAction.ALL_IN.equals(playerAction)) {
            return true;
        }

        // 大于当前剩余带入
        if (amount.compareTo(playerDO.getChipAmount()) > 0) {
            return false;
        }

        // 小于当前最大注额
        if (amount.compareTo(gameBO.getCurrentBetAmount()) < 0) {
            return false;
        }

        // 非前注、小盲、大盲，则需要判断一下规则
        if (!HoldemPlayerAction.ANTE.equals(playerAction) && !HoldemPlayerAction.BET_SMALL_BLIND.equals(playerAction)
                && !HoldemPlayerAction.BET_BIG_BLIND.equals(playerAction)) {
            // 最小注额
            if (amount.compareTo(tableRuleBO.getMinBetAmount()) < 0) {
                return false;
            }

            if (amount.compareTo(tableRuleBO.getMaxBetAmount()) > 0) {
                return false;
            }
        }

        // 加注必须大于等于当前注额2倍
        if (HoldemPlayerAction.RAISE.equals(playerAction)) {
            if (amount.compareTo(gameBO.getCurrentBetAmount().multiply(BigDecimal.valueOf(2))) < 0) {
                return false;
            }
        }

        return true;
    }

    /**
     * 下一个行动玩家座位号
     * 先去掉 fold，all in 玩家
     *
     * @return
     */
    private Integer nextActPlayerSeatNo(List<PlayerDO> playerDOS, Integer curSeatNo) {
        // 可行动的座位号，去除 fold 和 all in 玩家，当前下注玩家
        List<Integer> liveSeatNos = this.listLiveSeatNos(playerDOS, curSeatNo);
        if (CollectionUtils.isEmpty(liveSeatNos)) {
            return -1;
        }
        // todo: 这里有没有可能死循环
        int nextSeatNo = curSeatNo;
        while (true) {
            nextSeatNo = nextSeatNo % 8 + 1;
            if (liveSeatNos.contains(nextSeatNo)) {
                return nextSeatNo;
            }
        }
    }

    private List<Integer> listLiveSeatNos(List<PlayerDO> playerDOS, Integer curSeatNo) {
        // 可行动的座位号，去除 fold 和 all in 玩家，当前下注玩家
        return playerDOS.stream().filter(o -> {
                    HoldemPlayerBO playerBO = JacksonUtils.parseObject(o.getBizValue(), HoldemPlayerBO.class);
                    return playerBO.getFolded() != 0 && playerBO.getHasAllIn() != 0;
                }).map(PlayerDO::getSeatNo)
                .filter(seatNo -> !Objects.equals(seatNo, curSeatNo))
                .collect(Collectors.toList());
    }
}
