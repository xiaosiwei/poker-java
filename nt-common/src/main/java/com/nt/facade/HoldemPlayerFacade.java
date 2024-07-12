package com.nt.facade;

import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.*;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.components.game.handler.ActionHandlerFactory;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.PlayerHelper;
import com.nt.helper.TableHelper;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.model.req.game.CreateTableReqVO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.TableInfoReqVO;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.RiskControlService;
import com.nt.service.AppUserWalletService;
import com.nt.service.GamingDataService;
import com.nt.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HoldemPlayerFacade {
    @Resource
    private GameRepository gameRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;
    @Resource
    private WssFacade wssFacade;
    @Resource
    private HoldemPlayerReadyCache playerReadyCache;
    @Resource
    private RedisLock redisLock;

    @Resource
    private TableHelper tableHelper;

    @Resource
    private TableRepository tableRepository;

    @Resource
    private TableRuleRepository tableRuleRepository;

    @Resource
    private PlayerHelper playerHelper;

    @Resource
    private PlayerActionHelper playerActionHelper;

    @Resource
    private AppUserWalletService walletService;

    @Resource
    private WalletFacade walletFacade;

    @Resource
    private GamingDataService gamingDataService;

    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;

    @Resource
    private ActionHandlerFactory actionHandlerFactory;

    @Resource
    private RiskControlService userRiskControlService;

    @Resource
    private HoldemPlayerStatRepository holdemPlayerStatRepository;

    public HoldemWssMsgVO playerAction(Long userId, PlayerActionReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("user action，lock fail, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            PlayerDO playerDO = playerRepository.getByUserId(userId);

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, playerDO.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("user action，lock fail, tableId={}", playerDO.getTableId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(request.getGameId(), playerDO.getId());
                handlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.byCode(request.getPlayerAction()));
                handlerBO.getRunningData().setAmount(request.getAmount());

                if (null == handlerBO.getPlayerDO()) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
                }

                //执行链路
                actionHandlerFactory.getHoldemActionHandler().doHandler(handlerBO);
                //新增动作行为统计
                AsyncUtils.execute(() -> {
                    TableDO tableDO = handlerBO.getTableDO();
                    Integer allIn = HoldemPlayerAction.ALL_IN.equalByCode(request.getPlayerAction()) ? 1 : 0;
                    Integer raise = HoldemPlayerAction.RAISE.equalByCode(request.getPlayerAction()) ? 1 : 0;
                    holdemPlayerStatRepository.saveGameActStat(tableDO.getAdminUserId(), tableDO.getId(), playerDO.getId(), playerDO.getUserId(),
                            tableDO.getWalletType(), 0, 0, allIn, raise);
                });
                return handlerBO.getRunningData().getWssVO();
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    public HoldemReadyResVO ready(AppUserDO userDO, TableInfoReqVO request) {

        HoldemReadyResVO resVO = new HoldemReadyResVO(false, false);

        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("prepare，lock fail, userId={}", userDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            Long tableId = request.getTableId();
            PlayerDO playerDO = playerRepository.getByUserId(userDO.getId());
            Long joinedTableId = playerDO.getJoinedTableId();
            if (null == joinedTableId || joinedTableId.compareTo(tableId) != 0) {
                return resVO;
            }

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, request.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("join game fail，lock fail!!!");
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.READY_FAIL);
                }

                TableDO tableDO = tableRepository.getById(request.getTableId());
                if (!TableStatus.OPEN.equalByCode(tableDO.getStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_BUSI);
                }
                TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
                HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
                BigDecimal minAmt = null == tableRuleBO.getAnte() ? tableRuleBO.getBigBlindAmount() : tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
                minAmt = null == tableRuleBO.getGunAmount() ? minAmt : minAmt.add(tableRuleBO.getGunAmount());

                HoldemPlayerReadyDTO readyDTO;

                if (minAmt.compareTo(playerDO.getChipAmount()) >= 0) { //余额不足,需要带入
                    playerDO.toView();
                    playerRepository.updateById(playerDO);
                    resVO.setJoined(false);
                    resVO.setNeedBuyIn(true);
                    readyDTO = playerReadyCache.get(tableId.toString());
                } else {
                    readyDTO = playerReadyCache.addPlayer(tableId, playerDO.getId());
                    //成功加入
                    resVO.setJoined(true);
                }

                long sitNum = playerRepository.countByStatus(tableId, PlayerStatus.SIT_DOWN.getCode());
                if (readyDTO.getPlayerIds().size() >= sitNum) {
                    //开始游戏
                    tableHelper.startGame(tableDO, readyDTO);
                }
            }
            return resVO;
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    @Transactional(rollbackFor = Throwable.class)
    public Boolean leaveTable(AppUserDO userDO, Long tableId) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("leave tab，lock fail, userId={}", userDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId)) {
                if (!tableLock.getSuccess()) {
                    log.warn("leave tab，lock fail, userId={}", userDO.getId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getByUserId(userDO.getId());
                if (null == playerDO) {
                    return true;
                }
                if (PlayerStatus.ONLINE.equalByCode(playerDO.getStatus())) {
                    GameDO lastGame = gameRepository.getLastByTableId(tableId);
                    HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(lastGame.getId(), playerDO.getId());
                    handlerBO.getPlayerDO().setMarkStatus(PlayerMarkStatus.LEAVE.getCode());
                    return false;
                } else {
                    TableDO tableDO = tableRepository.getById(playerDO.getTableId());
                    if (null == tableDO) {
                        return true;
                    }
                    HoldemWssMsgVO wssMsgVO = holdemPlayerProcessor.playerLeave(tableDO, playerDO);
                    wssFacade.send4HoldemByTableId(tableDO.getId(), wssMsgVO);
                    return true;
                }
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    @Transactional(rollbackFor = Throwable.class)
    public JoinResVO buyIn(CreateTableReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId(), 2, 5)) {
            if (!lock.getSuccess()) {
                log.warn("buy in，lock fail, userId={}", userDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }

            TableDO tableDO = tableRepository.getById(request.getTableId());
            if (Objects.isNull(tableDO)) {
                // 如果没有id或者找不到桌子，再确认一下密码桌
                if (StringUtils.isNotBlank(request.getPassword())) {
                    tableDO = tableRepository.getByPassword(request.getPassword());
                    if (Objects.isNull(tableDO)) {
                        tableDO = tableHelper.createTable(userDO.getAdminUserId(), userDO.getId(), request.getPassword(), request.getTableRuleReqVO());
                    }
                }
            }

            if (!tableDO.getAdminUserId().equals(userDO.getAdminUserId())) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_NOT_EXIST);
            }

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableDO.getId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("buy in，lock fail, tableId={}", tableDO.getId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }

                List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());
                if (CollectionUtils.isNotEmpty(playerList)
                        && userRiskControlService.possibleCheating(RequestContext.getIp(), request.getLat(), request.getLng(),
                        playerList.stream().map(PlayerDO::getId).collect(Collectors.toList()))) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BUY_IN_FAIL);
                }

                PlayerDO playerDO = playerRepository.getOrCreate(userDO);
                //保存玩家记录
                userRiskControlService.saveUserExt(playerDO, RequestContext.getIp(), request.getLat(), request.getLng());

                Long joinedTableId = playerDO.getJoinedTableId();
                //判断是否已经存在进行中的其他对局
                if (joinedTableId != null && joinedTableId.compareTo(request.getTableId()) != 0) {
                    return new JoinResVO(false, joinedTableId);
                }
                TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
                // 校验钱包，并做好相应转换工作
                AssertUtils.isTrue(amountCheckAndTrans(userDO.getId(), tableRuleDO, request.getBuyInAmount())
                        , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);
                //布置Player的位置等初始化信息
                playerHelper.updatePlayerInfo(playerDO, tableDO, request.getBuyInAmount(), request.getSeatNo(), false);

                if (null == playerDO.getSeatNo()) {
                    log.warn("buy in，has not seat。tableId={}, userId={}", tableDO.getId(), playerDO.getUserId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BUY_IN_FAIL);
                }
                // 新增 Player动作
                playerActionHelper.createPlayerAction(null, playerDO, tableDO, request.getBuyInAmount(), TableAction.BUY_IN, null);
                HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
                tableAct.setAct(TableAction.BUY_IN.getCode());
                tableAct.setAmt(request.getBuyInAmount());
                tableAct.setAfterAmt(request.getBuyInAmount());
                tableAct.setPlayerId(playerDO.getId());
                tableAct.setSeatNo(playerDO.getSeatNo());
                msgVO.getTableActList().add(tableAct);
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);

                TableDO finalTab = tableDO;
                //新增带入统计
                AsyncUtils.execute(() -> holdemPlayerStatRepository.saveBuyInOutStat(finalTab.getAdminUserId(), finalTab.getId(), playerDO.getId(), playerDO.getUserId(),
                        finalTab.getWalletType(), request.getBuyInAmount(), BigDecimal.ZERO));

                return new JoinResVO(true, null);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }

    }

    public JoinResVO view(AppUserDO userLogin, TableInfoReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userLogin.getId(), 2, 5)) {
            if (!lock.getSuccess()) {
                log.warn("view，lock fail, userId={}", userLogin.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, request.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("view，lock fail, tableId={}", request.getTableId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getOrCreate(userLogin);

                if (PlayerStatus.ONLINE.equalByCode(playerDO.getStatus()) || PlayerStatus.SIT_DOWN.equalByCode(playerDO.getStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.PLAYING_GAME);
                }

                Long joinedTableId = playerDO.getJoinedTableId();
                if (null != joinedTableId && joinedTableId.compareTo(request.getTableId()) != 0) {
                    return new JoinResVO(false, joinedTableId);
                }
                TableDO tableDO = tableRepository.getById(request.getTableId());

                if (!tableDO.getAdminUserId().equals(userLogin.getAdminUserId())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_NOT_EXIST);
                }

                PlayerDO updated = new PlayerDO();
                updated.setId(playerDO.getId());
                updated.setTableId(tableDO.getId());
                updated.setStatus(PlayerStatus.VIEW.getCode());
                updated.setRoomType(tableDO.getRoomType());
                return new JoinResVO(true, null);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    public JoinResVO alreadyJoinTableId(AppUserDO userLogin) {
        GamePlayerRelationDO relationDO = gamePlayerRelationRepository.getByUserIdAndGameStatus(userLogin.getId(), GameStatus.RUNNING.getCode());
        JoinResVO joinResVO = new JoinResVO();
        joinResVO.setSuccess(true);
        joinResVO.setAlreadyJoinTableId(null == relationDO ? null : relationDO.getTableId());
        return joinResVO;
    }

    @Transactional(rollbackFor = Throwable.class)
    public BuyIncrResVO buyIncr(Long userId, BuyIncrReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("user action，lock fail, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            PlayerDO playerDO = playerRepository.getByUserId(userId);
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, playerDO.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("user action，lock fail, tableId={}", playerDO.getTableId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(request.getGameId(), playerDO.getId());
                handlerBO.getRunningData().setIncrStatus(request.getIncrStatus());
                actionHandlerFactory.getHoldemBuyIncrHandler().doHandler(handlerBO);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
        return new BuyIncrResVO(request.getIncrStatus());
    }

    /**
     * 暂时先放这，想不到有其它哪里需要具现化的逻辑
     * 1. 校验用户钱包与带入金额
     * 2. 校验带入金额与房间规则
     * 3. 校验用户钱包与房间规则
     * 4. 扣除带入部分 coin_balance
     * 5. 如果coin_balance不足，则先兑换成金币，再买入
     */
    private boolean amountCheckAndTrans(Long userId, TableRuleDO tableRuleDO, BigDecimal buyInAmount) {
        AssertUtils.notNull(tableRuleDO, IResponseStatusMsg.APIEnum.HOLDEM_TYPE_NOT_EXIST);
        WalletTypeEnum walletType = WalletTypeEnum.byCode(tableRuleDO.getWalletType());
        // 最小带入和最大带入判断
        AssertUtils.isTrue(tableRuleDO.getMinBuyInAmount().compareTo(buyInAmount) <= 0
                        && tableRuleDO.getMaxBuyInAmount().compareTo(buyInAmount) >= 0
                , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);


        // 带入金额必须大于等于 0
        // 余额必须大于等于带入金额
        AssertUtils.isTrue(Objects.nonNull(buyInAmount) && buyInAmount.compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);

        BigDecimal balance = walletService.getBalance(userId, walletType);
        // 如果量不够，直接转换 (反正会回滚)
        if (balance.compareTo(buyInAmount) < 0) {
            walletFacade.exchangeTarget(userId, buyInAmount.subtract(balance), walletType);
        }

        return walletService.op(userId, walletType, WalletBizTypeEnum.BUY_IN, Strings.EMPTY, buyInAmount);
    }


}
