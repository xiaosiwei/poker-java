package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.cache.ActionExpireCache;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.cache.UserTableCache;
import com.nt.common.constants.AppConstant;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableAction;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.facade.DividendFacade;
import com.nt.helper.PlayerActionHelper;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.service.AppUserWalletService;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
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

@Component
@Slf4j
public class HoldemPlayerProcessor implements IPlayerProcessor {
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
    private UserTableCache userTableCache;

    @Resource
    private ActionExpireCache actionExpireCache;

    @Override
    public PlayerDO initBizValue(PlayerDO playerDO, TableDO tableDO) {
        playerDO.setBizValue(JacksonUtils.toJsonString(new HoldemPlayerBO()));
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

    public List<HoldemPlayerResVO> listPlayerResByGameId(Long gameId) {
        List<PlayerDO> playerDOS = playerRepository.listOnlineByGameId(gameId);
        return this.buildHoldemPlayerResVO(playerDOS);
    }

    public List<HoldemPlayerResVO> listPlayerResByTableId(Long tableId) {
        List<PlayerDO> playerDOS = playerRepository.listOnlineByTableId(tableId);
        return this.buildHoldemPlayerResVO(playerDOS);
    }

    private List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS) {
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
     */
    public void initGamePlayers(GameDO newGame, List<PlayerDO> playerDOS, HoldemTableRuleResVO tableRuleResVO, HoldemGameBO gameBO) {
        // 全部置为游戏中
        for (PlayerDO playerDO : playerDOS) {
            playerDO.setGameId(newGame.getId());
            playerDO.setStatus(PlayerStatus.ONLINE.getCode());
            playerDO.setBizValue(JacksonUtils.toJsonString(new HoldemPlayerBO()));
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
    public HoldemGameStageVO check(Long playerId) {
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
        return this.toNextStageAndUpdateDB(gameDO, gameBO, playerDO, null, HoldemPlayerAction.CHECK);
    }

    /**
     * fold操作
     *
     * @param playerId
     */
    public HoldemGameStageVO fold(Long playerId) {
        PlayerDO playerDO = playerRepository.getById(playerId);
        HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);

        GameDO gameDO = gameRepository.getById(playerDO.getGameId());

        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(playerDO.getTableId());
        if (!betCheck(playerDO, gameDO, tableRuleDO, null, HoldemPlayerAction.CHECK)) {
            return null;
        }
        playerActionHelper.createPlayerAction(gameDO.getAdminUserId(), playerId, gameDO.getWalletType(), BigDecimal.ZERO, null, HoldemPlayerAction.CHECK.getCode());
        // 更新player状态为fold
        playerBO.setFolded(1);
        playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));

        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        return this.toNextStageAndUpdateDB(gameDO, gameBO, playerDO, null, HoldemPlayerAction.FOLD);
    }


    /**
     * 有比较多冗余IO，先这样写，后续再考虑优化
     *
     * @param amount
     * @param playerAction
     * @return
     */
    @Transactional(rollbackFor = Throwable.class)
    public HoldemGameStageVO bet(PlayerDO playerDO, GameDO gameDO, BigDecimal amount, HoldemPlayerAction playerAction) {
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

        return this.toNextStageAndUpdateDB(gameDO, gameBO, playerDO, amount, playerAction);
    }

    public HoldemGameStageVO toNextStageAndUpdateDB(GameDO gameDO, HoldemGameBO gameBO, PlayerDO playerDO, BigDecimal amount,
                                                    HoldemPlayerAction playerAction) {
        // 轮次翻转｜结束游戏｜结算
        HoldemGameStageVO wssMsgVO = holdemGameProcessor.advanceGameStage(playerDO, gameDO, gameBO);
        //本次action所产生的消息内容
        wssMsgVO.setGameAct(this.buildHoldemWssGameActionMsgVO(playerDO, amount, playerAction));

        List<HoldemWssMsgVO> leaveMsgList = new ArrayList<>();
        //计算都在前面完成，所有的数据库操作都集中到这里进行
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            if (null != playerAction) {
                // 新增相应action
                playerActionHelper.createPlayerAction(playerDO.getAdminUserId(), playerDO.getId(), gameDO.getWalletType(), amount, null, playerAction.getCode());
            }
            // 更新player
            playerRepository.updateById(playerDO);
            // 更新game
            gameRepository.updateById(gameDO);
            // 结算信息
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
                update.setId(gameDO.getId());
                update.setStatus(TableStatus.OPEN.getCode());
                tableRepository.updateById(update);
                //清理离场的player
                List<PlayerDO> playerDOS = playerRepository.listMarkLeaveByGameId(gameDO.getId());
                if (CollectionUtils.isNotEmpty(playerDOS)) {
                    TableDO tableDO = tableRepository.getById(gameDO.getTableId());
                    for (PlayerDO player : playerDOS) {
                        HoldemWssMsgVO leaveMsg = this.playerLeave(tableDO, player);
                        if (null != leaveMsg) {
                            leaveMsgList.add(leaveMsg);
                        }
                    }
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

    public HoldemWssMsgVO playerLeave(TableDO tableDO, PlayerDO playerDO) {
        PlayerDO updated = new PlayerDO();
        updated.setId(playerDO.getId());
        updated.setStatus(PlayerStatus.LEAVE.getCode());
        //有剩余带入金额
        if (null != playerDO.getChipAmount() && BigDecimal.ZERO.compareTo(playerDO.getChipAmount()) > 0) {
            if (!walletService.op(playerDO.getUserId(), WalletTypeEnum.byCode(tableDO.getWalletType()),
                    WalletBizTypeEnum.HOLDEM_OUT, SimpleSnowflake.nextId() + "", playerDO.getChipAmount())) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_ADD_FAIL);
            }
            // 清理金额
            updated.setChipAmount(BigDecimal.ZERO);
        }
        // 游戏|业务数据
        updated.setGameId(-1L);
        updated.setBizValue(JSON.toJSONString(new HoldemPlayerBO()));
        updated.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerRepository.updateById(updated);
        //解绑玩家 && 桌子关系
        userTableCache.unbind(playerDO.getUserId(), tableDO.getId());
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
}
