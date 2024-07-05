package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.cache.ActionExpireCache;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.*;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.facade.DividendFacade;
import com.nt.helper.PlayerActionHelper;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.service.AppUserWalletService;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemPlayerProcessor {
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
    @Resource
    private DividendFacade dividendFacade;
    @Resource
    private AppUserWalletService walletService;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private HoldemPlayerReadyCache playerReadyCache;

    @Resource
    private ActionExpireCache actionExpireCache;

    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;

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

    public List<HoldemPlayerResVO> listPlayerResByGameId(Long gameId) {
        List<GamePlayerRelationDO> relationList = gamePlayerRelationRepository.listByGameId(gameId);
        if (CollectionUtils.isEmpty(relationList)) {
            return new ArrayList<>();
        }
        List<PlayerDO> playerDOS = playerRepository.listByIds(relationList.stream().map(GamePlayerRelationDO::getPlayerId).collect(Collectors.toList()));
        return buildHoldemPlayerResVO(playerDOS, relationList);
    }

    public static List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS, List<GamePlayerRelationDO> relationList) {

        Map<Long, PlayerDO> playerMap = playerDOS.stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));

        List<HoldemPlayerResVO> result = Lists.newArrayList();

        for (GamePlayerRelationDO relationDO : relationList) {
            PlayerDO playerDO = playerMap.get(relationDO.getPlayerId());
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, relationDO);
            result.add(resVO);
        }
        return result;
    }

    public static List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS, List<HoldemGamePlayerRelationBO> relationList) {

        Map<Long, PlayerDO> playerMap = playerDOS.stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));

        List<HoldemPlayerResVO> result = Lists.newArrayList();

        for (GamePlayerRelationDO relationDO : relationList) {
            PlayerDO playerDO = playerMap.get(relationDO.getPlayerId());
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, relationDO);
            result.add(resVO);
        }
        return result;
    }

    /**
     * 初始化游戏玩家，返回影响的 gameBO
     * 1. gameId
     * 2. 下前注
     * 3. 下小盲，下大盲
     */
    public void initGamePlayers(TableDO tableDO, GameDO newGame, List<PlayerDO> playerDOS, HoldemTableRuleResVO tableRuleResVO) {

        HoldemGameBO gameBO = JSON.parseObject(newGame.getBizValue(), HoldemGameBO.class);

        //所有玩家状态更新为游戏中
        playerRepository.updateStatus(playerDOS.stream().map(PlayerDO::getId).collect(Collectors.toList()), PlayerStatus.ONLINE.getCode());

        //创建游戏-玩家关系
        List<GamePlayerRelationDO> relationList = playerDOS.stream().map(player -> new GamePlayerRelationDO(tableDO, player, newGame, gameBO)).collect(Collectors.toList());

        //更新游戏牌组
        GameDO updated = new GameDO();
        updated.setId(newGame.getId());
        updated.setBizValue(JSON.toJSONString(gameBO));
        gameRepository.updateById(updated);
        //更新玩家-游戏关系
        gamePlayerRelationRepository.saveBatch(relationList);
        //少一些sql查询
        Map<Long, GamePlayerRelationDO> relationMap = relationList.stream().collect(Collectors.toMap(GamePlayerRelationDO::getPlayerId, relation -> relation));
        // 前注
        if (BigDecimal.ZERO.compareTo(tableRuleResVO.getAnte()) < 0) {
            for (PlayerDO playerDO : playerDOS) {
                bet(playerDO, relationMap.get(playerDO.getId()), newGame, null, HoldemPlayerAction.ANTE);
            }
        }

        // 小盲，这里只能按顺序，所以多个for
        for (PlayerDO playerDO : playerDOS) {
            if (gameBO.getSmallBlindPosition().equals(playerDO.getSeatNo())) {
                bet(playerDO, relationMap.get(playerDO.getId()), newGame, null, HoldemPlayerAction.BET_SMALL_BLIND);
                break;
            }
        }
        // 大盲
        for (PlayerDO playerDO : playerDOS) {
            if (gameBO.getBigBlindPosition().equals(playerDO.getSeatNo())) {
                bet(playerDO, relationMap.get(playerDO.getId()), newGame, null, HoldemPlayerAction.BET_BIG_BLIND);
                break;
            }
        }
    }

    /**
     * CHECK操作
     */
    public HoldemGameStageVO check(PlayerDO playerDO, GameDO gameDO, GamePlayerRelationDO relationDO) {
        HoldemGamePlayerBO playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
        // 判断是否可以check
        if (!betCheck(playerDO, relationDO, gameDO, tableRuleDO, null, HoldemPlayerAction.CHECK)) {
            return null;
        }
        // 如果小于当前最大下注，则不能 CHECK
        if (playerBO.getCurrentBet().compareTo(gameBO.getCurrentBetAmount()) < 0) {
            return null;
        }
        return this.toNextStageAndUpdateDB(tableDO, gameDO, gameBO, relationDO, playerDO, null, HoldemPlayerAction.CHECK);
    }

    /**
     * fold操作
     */
    public HoldemGameStageVO fold(PlayerDO playerDO, GameDO gameDO, GamePlayerRelationDO relationDO) {
        HoldemGamePlayerBO playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
        if (!betCheck(playerDO, relationDO, gameDO, tableRuleDO, null, HoldemPlayerAction.FOLD)) {
            return null;
        }
        playerActionHelper.createPlayerAction(gameDO, playerDO, tableDO, BigDecimal.ZERO, null, HoldemPlayerAction.CHECK.getCode());
        // 更新player状态为fold
        playerBO.setFolded(1);
        relationDO.setBizValue(JSON.toJSONString(playerBO));
        relationDO.setBizPlayerStatus(BizPlayerStatus.FOLD.getCode());
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        return this.toNextStageAndUpdateDB(tableDO, gameDO, gameBO, relationDO, playerDO, null, HoldemPlayerAction.FOLD);
    }

    @Transactional(rollbackFor = Throwable.class)
    public HoldemGameStageVO bet(PlayerDO playerDO, GamePlayerRelationDO relationDO, GameDO gameDO, BigDecimal amount, HoldemPlayerAction playerAction) {
        HoldemGamePlayerBO playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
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
                relationDO.setBizPlayerStatus(BizPlayerStatus.ALL_IN.getCode());
                playerBO.setHasAllIn(1); //用户ALL-IN
                break;
        }

        if (!betCheck(playerDO, relationDO, gameDO, tableRuleDO, amount, playerAction)) {
            throw new RuntimeException("op error");
        }

        if (HoldemPlayerAction.RAISE.equals(playerAction)) { //加注需要更新当前加注的金额
            gameBO.setCurrentRaise(amount);
        }

        // 更新 player相关数据
        AssertUtils.isTrue(playerDO.getChipAmount().compareTo(amount) >= 0, IResponseStatusMsg.APIEnum.BET_ERROR);
        playerBO.setCurrentBet(playerBO.getCurrentBet().add(amount));
        playerDO.setChipAmount(playerDO.getChipAmount().subtract(amount));
        //更新relation
        relationDO.setBizValue(JacksonUtils.toJsonString(playerBO));

        //更新奖池金额
        if (Objects.nonNull(amount)) {
            gameBO.setPot(gameBO.getPot().add(amount));
            if (gameBO.getCurrentBetAmount().compareTo(playerBO.getCurrentBet()) < 0) {
                gameBO.setCurrentBetAmount(playerBO.getCurrentBet()); //更新当前最大注额
            }
        }
        //下轮结束座位转移到当前加注者
        if (HoldemPlayerAction.RAISE.equals(playerAction)) {
            gameBO.setNextRoundStartSeatNo(playerDO.getSeatNo());
        }
        return this.toNextStageAndUpdateDB(tableDO, gameDO, gameBO, relationDO, playerDO, amount, playerAction);
    }

    public HoldemGameStageVO toNextStageAndUpdateDB(TableDO tableDO, GameDO gameDO, HoldemGameBO gameBO, GamePlayerRelationDO relationDO,
                                                    PlayerDO playerDO, BigDecimal amount, HoldemPlayerAction playerAction) {

        HoldemGameStageVO wssMsgVO = null != playerAction && playerAction.isPreAct()
                ? new HoldemGameStageVO() : holdemGameProcessor.advanceGameStage(gameDO.getId(), relationDO, gameBO, playerAction);
        //将BO写回到DO
        gameDO.setBizValue(JSON.toJSONString(gameBO));
        //本次action所产生的消息内容
        wssMsgVO.setGameAct(this.buildHoldemWssGameActionMsgVO(playerDO, amount, playerAction));

        List<HoldemWssMsgVO> leaveMsgList = new ArrayList<>();
        //计算都在前面完成，所有的数据库操作都集中到这里进行
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            if (null != playerAction) {
                // 新增相应action
                playerActionHelper.createPlayerAction(gameDO, playerDO, tableDO, amount, null, playerAction.getCode());
            }
            // 更新player
            PlayerDO updatePlayer = new PlayerDO();
            updatePlayer.setId(playerDO.getId());
            updatePlayer.setChipAmount(playerDO.getChipAmount());
            playerRepository.updateById(updatePlayer);
            // 更新game
            if (null != wssMsgVO.getSettlementBO()) { //游戏结束
                gameDO.setStatus(GameStatus.CLOSE.getCode());
            }
            gameRepository.updateById(gameDO);
            if (null != relationDO) {
                //更新relation
                gamePlayerRelationRepository.updateById(relationDO);
            }
            // 游戏结束 && 结算
            if (null != wssMsgVO.getSettlementBO()) {
                //胜利者
                List<GameSettlementBO.GameWinnerInfo> winners = wssMsgVO.getSettlementBO().getWinners();
                if (CollectionUtils.isNotEmpty(winners)) {
                    for (GameSettlementBO.GameWinnerInfo winner : winners) {
                        playerRepository.addChipAmount(winner.getPlayerId(), winner.getAmount());
                    }
                }
                //保险逻辑
                if (IncrStatus.DONE.equalByCode(gameBO.getIncrStatus())) {
                    boolean isWinner = false;
                    for (GameSettlementBO.GameWinnerInfo winner : winners) {
                        if (winner.getPlayerId().equals(gameBO.getIncrPlayerId())) {
                            isWinner = true;
                            break;
                        }
                    }
                    log.info("结算，保险逻辑处理，playerId={}, isWinner={}", gameBO.getIncrPlayerId(), isWinner);
                    if (!isWinner) {
                        //买中保险，则将保险获取的金额加入到带入金额
                        playerRepository.addChipAmount(gameBO.getIncrPlayerId(), gameBO.getIncrAmount().multiply(gameBO.getIncrOdds()));
                    }
                }
                //分成
                List<GameSettlementBO.DividendInfo> dividends = wssMsgVO.getSettlementBO().getDividends();
                if (CollectionUtils.isNotEmpty(dividends)) {
                    for (GameSettlementBO.DividendInfo dividend : dividends) {
                        dividendFacade.dividend(dividend.getWalletType(), dividend.getUserId(),
                                dividend.getAmount(), dividend.getDividendRate());
                    }
                }
                //更新table状态
                TableDO update = new TableDO();
                update.setId(gameDO.getTableId());
                update.setStatus(TableStatus.OPEN.getCode());
                tableRepository.updateById(update);
                //清理离场的player
                List<PlayerDO> playerDOS = playerRepository.listMarkLeaveByTableId(gameDO.getId());
                if (CollectionUtils.isNotEmpty(playerDOS)) {
                    for (PlayerDO player : playerDOS) {
                        HoldemWssMsgVO leaveMsg = this.playerLeave(tableDO, player);
                        if (null != leaveMsg) {
                            leaveMsgList.add(leaveMsg);
                        }
                    }
                }
                //更新所有游戏-玩家关系，游戏状态-结束
                gamePlayerRelationRepository.updateGameStatus(gameDO.getId(), GameStatus.CLOSE.getCode());
                //所有玩家更新为坐下状态
                List<PlayerDO> onTablePlayerList = playerRepository.listOnTableByTableId(gameDO.getTableId());
                if (CollectionUtils.isNotEmpty(onTablePlayerList)) {
                    playerRepository.updateStatus(onTablePlayerList.stream().map(PlayerDO::getId).collect(Collectors.toList()), PlayerStatus.SIT_DOWN.getCode());
                }
                //重置游戏等待时间
                playerReadyCache.resetBeginMatchMills(gameDO.getTableId());
                //超时缓存
                if (null != wssMsgVO.getNextAct()) {
                    long expireMills = actionExpireCache.add(PlayerExpireAction.FOLD, gameDO.getId(), playerDO.getId());
                    wssMsgVO.getNextAct().setExpireMills(expireMills);
                }
                if (null != wssMsgVO.getIncrAct()) {
                    long expireMills = actionExpireCache.add(PlayerExpireAction.NO_INCR, gameDO.getId(), playerDO.getId());
                    wssMsgVO.getIncrAct().setExpireMills(expireMills);
                }
            }
        });
        wssMsgVO.setLeaveMsgList(leaveMsgList);
        return wssMsgVO;
    }

    private HoldemWssGameActionMsgVO buildHoldemWssGameActionMsgVO(PlayerDO playerDO, BigDecimal amount, HoldemPlayerAction playerAction) {
        if (playerAction == null) {
            return null;
        }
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
    private Boolean betCheck(PlayerDO playerDO, GamePlayerRelationDO relationDO, GameDO gameDO, TableRuleDO tableRuleDO, BigDecimal amount, HoldemPlayerAction playerAction) {
        HoldemGamePlayerBO playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);

        // 弃权 ｜ all-in
        if (BooleanUtils.toBoolean(playerBO.getFolded()) || BooleanUtils.toBoolean(playerBO.getHasAllIn())) {
            log.warn("当前玩家已经弃牌或ALL_IN，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
            return false;
        }

        //前注是所有人都需要下的
        if (playerAction.isPreAct()) {
            return true;
        }

        // 不是当前可操作 (按座位号),
        if (!playerDO.getSeatNo().equals(gameBO.getCurSeatNo())) {
            log.warn("当前玩家并非当前行动座位，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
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
            log.warn("当前玩家带入金额不足，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
            return false;
        }

        //当前下注 < 最大注额 - 已下注额
        if (amount.compareTo(gameBO.getCurrentBetAmount().subtract(playerBO.getCurrentBet())) < 0) {
            log.warn("当前玩家操作金额低于最小跟注金额，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
            return false;
        }

        // 加注必须大于等于当前注额2倍,且在最大和最小加注之间
        if (HoldemPlayerAction.RAISE.equals(playerAction)) {
            if (amount.compareTo(gameBO.getCurrentRaise().multiply(BigDecimal.valueOf(2))) < 0) {
                log.warn("当前玩家加注金额小于当前注额的两倍，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
                return false;
            }

            if (amount.compareTo(tableRuleBO.getMinRaiseAmount()) < 0) {
                log.warn("当前玩家加注金额小于最小加注金额，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
                return false;
            }

            if (amount.compareTo(tableRuleBO.getMaxRaiseAmount()) > 0) {
                log.warn("当前玩家加注金额超过最大加注金额，无法操作，gameId={}, playerId={}, act={}", gameDO.getId(), playerDO.getId(), playerAction);
                return false;
            }
        }

        return true;
    }

    public HoldemWssMsgVO playerLeave(TableDO tableDO, PlayerDO playerDO) {
        PlayerDO updated = new PlayerDO();
        updated.setId(playerDO.getId());
        //有剩余带入金额
        if (null != playerDO.getChipAmount() && BigDecimal.ZERO.compareTo(playerDO.getChipAmount()) < 0) {
            if (!walletService.op(playerDO.getUserId(), WalletTypeEnum.byCode(tableDO.getWalletType()),
                    WalletBizTypeEnum.HOLDEM_OUT, SimpleSnowflake.nextId() + "", playerDO.getChipAmount())) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_ADD_FAIL);
            }
            // 清理金额
            updated.setChipAmount(BigDecimal.ZERO);
            updated.setTotalChipAmount(BigDecimal.ZERO);
        }
        // 清理 游戏|业务数据
        updated.clearBiz();
        updated.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerRepository.updateById(updated);
        //删除桌子ready缓存
        playerReadyCache.remove(tableDO.getId(), playerDO.getId());
        //构建消息
        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.LEAVE.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(BigDecimal.ZERO);
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        msgVO.setTableAct(tableAct);
        return msgVO;
    }

    public List<PlayerDO> listAllByTableId(Long tableId) {
        return playerRepository.listAllByTableId(tableId);
    }
}
