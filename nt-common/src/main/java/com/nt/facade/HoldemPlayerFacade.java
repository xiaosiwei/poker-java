package com.nt.facade;

import com.nt.common.cache.GameActionExpireCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.*;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.TableType;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.components.game.handler.ActionHandlerFactory;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.PlayerHelper;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.req.game.BuyInReqVO;
import com.nt.model.req.game.ChangeSeatReqVO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.TableInfoReqVO;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserWalletService;
import com.nt.service.GamingDataService;
import com.nt.service.RiskControlService;
import com.nt.utils.AssertUtils;
import com.nt.utils.AsyncUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.RequestContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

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
    private RedisLock redisLock;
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

    @Resource
    private GameActionExpireCache gameActionExpireCache;

    @Resource
    private TransactionTemplate transactionTemplate;

    public HoldemWssMsgVO playerAction(Long userId, PlayerActionReqVO request, boolean expireOp) {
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

                if (expireOp && null != gameActionExpireCache.get(request.getGameId().toString())) {
                    log.warn("redis expire key -> auto fold action, key exist, give up operation, gameId={}", request.getGameId());
                    return null;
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
                log.error("api runtime exception", t);
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    @Transactional(rollbackFor = Throwable.class)
    public Boolean standUp(Long userId, Long tableId, Boolean needBuyIn) {
        boolean success = false;
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("user stand up，lock fail, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId)) {
                if (!tableLock.getSuccess()) {
                    log.warn("user stand up，lock fail, tableId={}", tableId);
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }

                PlayerDO playerDO = playerRepository.getByUserId(userId);
                if (!PlayerStatus.SIT_DOWN.equalByCode(playerDO.getStatus())
                        && !PlayerStatus.ONLINE.equalByCode(playerDO.getStatus())) {
                    log.warn("user stand up，current user is not sit down or gaming, ignore, userId={}", userId);
                    return false;
                }

                if (!tableId.equals(playerDO.getTableId())) {
                    log.warn("user sit down，current user is not in this table, userId={}, curTableNo={}, requestTableNo={}", userId, playerDO.getTableId(), tableId);
                    return false;
                }

                HoldemTableActionMsgVO actionMsgVO = null;

                if (PlayerStatus.ONLINE.equalByCode(playerDO.getStatus())) {
                    GameDO lastGame = gameRepository.getLastByTableId(playerDO.getTableId());
                    HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(lastGame.getId(), playerDO.getId());
                    if (BizPlayerStatus.FOLD.equalByCode(handlerBO.getRelationDO().getBizPlayerStatus())) { //如果是弃牌，可以立即离场
                        actionMsgVO = holdemPlayerProcessor.standUp(playerDO, true, needBuyIn);
                        success = true;
                    } else {
                        handlerBO.getPlayerDO().setMarkStatus(PlayerMarkStatus.STAND_UP.getCode());
                        gamingDataService.refresh(handlerBO, false);
                    }
                } else {
                    actionMsgVO = holdemPlayerProcessor.standUp(playerDO, true, needBuyIn);
                    success = true;
                }

                if (null != actionMsgVO) {
                    //构建消息
                    HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                    msgVO.getTableActList().add(actionMsgVO);
                    //发送站起消息
                    wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);
                }

            }
            return success;
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    @Transactional(rollbackFor = Throwable.class)
    public HoldemReadyResVO sitDown(Long userId, Long tableId) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("user stand up，lock fail, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId)) {
                if (!tableLock.getSuccess()) {
                    log.warn("user stand up，lock fail, tableId={}", tableId);
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getByUserId(userId);
                if (!PlayerStatus.STAND_UP.equalByCode(playerDO.getStatus())) {
                    log.warn("user sit down，current user is not sit stand up, ignore, userId={}", userId);
                    return new HoldemReadyResVO(true, false);
                }
                if (!tableId.equals(playerDO.getTableId())) {
                    log.warn("user sit down，current user is not in this table, userId={}, curTableNo={}, requestTableNo={}", userId, playerDO.getTableId(), tableId);
                    return new HoldemReadyResVO(false, false);
                }

                TableDO tableDO = tableRepository.getById(tableId);
                TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
                HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
                BigDecimal minAmt = null == tableRuleBO.getAnte() ? tableRuleBO.getBigBlindAmount() : tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
                minAmt = null == tableRuleBO.getGunAmount() ? minAmt : minAmt.add(tableRuleBO.getGunAmount());
                if (playerDO.getChipAmount().compareTo(minAmt) <= 0) {
                    log.warn("user sit down fail, chipAmount is not enough, userId={}, curTableNo={}, requestTableNo={}, chipAmt={}, minAmt={}",
                            userId, playerDO.getTableId(), tableId, playerDO.getChipAmount(), minAmt);
                    return new HoldemReadyResVO(false, true);
                }
                HoldemTableActionMsgVO actionMsgVO = holdemPlayerProcessor.sitDown(playerDO);
                //构建消息
                HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                msgVO.getTableActList().add(actionMsgVO);
                //发送站起消息
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);
                return new HoldemReadyResVO(true, false);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

//    public HoldemReadyResVO ready(AppUserDO userDO, TableInfoReqVO request) {
//
//        HoldemReadyResVO resVO = new HoldemReadyResVO(false, false);
//
//        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
//            if (!lock.getSuccess()) {
//                log.warn("prepare，lock fail, userId={}", userDO.getId());
//                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
//            }
//            Long tableId = request.getTableId();
//            PlayerDO playerDO = playerRepository.getByUserId(userDO.getId());
//            Long joinedTableId = playerDO.getJoinedTableId();
//            if (null == joinedTableId || joinedTableId.compareTo(tableId) != 0) {
//                return resVO;
//            }
//
//            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, request.getTableId())) {
//                if (!tableLock.getSuccess()) {
//                    log.warn("join game fail，lock fail!!!");
//                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.READY_FAIL);
//                }
//
//                TableDO tableDO = tableRepository.getById(request.getTableId());
//                if (!TableStatus.OPEN.equalByCode(tableDO.getStatus())) {
//                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_BUSI);
//                }
//                TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
//                HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
//                BigDecimal minAmt = null == tableRuleBO.getAnte() ? tableRuleBO.getBigBlindAmount() : tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
//                minAmt = null == tableRuleBO.getGunAmount() ? minAmt : minAmt.add(tableRuleBO.getGunAmount());
//
//                HoldemPlayerReadyDTO readyDTO;
//
//                if (minAmt.compareTo(playerDO.getChipAmount()) >= 0) { //余额不足,需要带入
//                    playerDO.toView();
//                    playerRepository.updateById(playerDO);
//                    resVO.setJoined(false);
//                    resVO.setNeedBuyIn(true);
//                    readyDTO = playerReadyCache.get(tableId.toString());
//                } else {
//                    readyDTO = playerReadyCache.addPlayer(tableId, playerDO.getId());
//                    log.info("player ready，success, playerId={}, readyDTO={}", playerDO.getId(), JSON.toJSONString(readyDTO));
//                    //成功加入
//                    resVO.setJoined(true);
//                }
//
//                if (TableType.TURBO_DOLLAR.equalByCode(tableDO.getTableType())) {//快速场必须满座
//                    if (null != readyDTO && readyDTO.getPlayerIds().size() >= tableDO.getTablePlayerNumLimit()) {
//                        //开始游戏
//                        tableHelper.startGame(tableDO, readyDTO);
//                    }
//                } else {
//                    long sitNum = playerRepository.countByStatus(tableId, PlayerStatus.SIT_DOWN.getCode());
//                    if (null != readyDTO && readyDTO.getPlayerIds().size() >= sitNum) {
//                        //开始游戏
//                        tableHelper.startGame(tableDO, readyDTO);
//                    }
//                }
//            }
//            return resVO;
//        } catch (Throwable t) {
//            if (t instanceof APIRuntimeException) {
//                throw (APIRuntimeException) t;
//            }
//            log.error("unknow exception", t);
//            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
//        }
//    }

    @Transactional(rollbackFor = Throwable.class)
    public Boolean leaveTable(Long userId, Long tableId, PlayerStatus playerStatus) {

        if (null == tableId) {
            PlayerDO playerDO = playerRepository.getByUserId(userId);
            if (null != playerDO && playerDO.getTableId() != null && playerDO.getTableId() > 0) {
                tableId = playerDO.getTableId();
            }
        }

        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("leave tab，lock fail, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId)) {
                if (!tableLock.getSuccess()) {
                    log.warn("leave tab，lock fail, userId={}", userId);
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getByUserId(userId);
                if (null == playerDO) {
                    return true;
                }

                if (null != playerStatus && !playerStatus.equalByCode(playerDO.getStatus())) {
                    log.warn("leave tab, current player status is not des status, playerId={}, curStatus={}, requireStatus={}",
                            playerDO.getId(), playerDO.getStatus(), playerStatus.getCode());
                    return false;
                }

                if (PlayerStatus.ONLINE.equalByCode(playerDO.getStatus())) {
                    GameDO lastGame = gameRepository.getLastByTableId(tableId);
                    HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(lastGame.getId(), playerDO.getId());
                    if (BizPlayerStatus.FOLD.equalByCode(handlerBO.getRelationDO().getBizPlayerStatus())) { //如果是弃牌，可以立即离场
                        holdemPlayerProcessor.playerLeave(handlerBO.getTableDO(), playerDO);
                        return true;
                    } else {
                        handlerBO.getPlayerDO().setMarkStatus(PlayerMarkStatus.LEAVE.getCode());
                        gamingDataService.refresh(handlerBO, false);
                        return false;
                    }
                } else {
                    TableDO tableDO = tableRepository.getById(playerDO.getTableId());
                    if (null != tableDO) {
                        holdemPlayerProcessor.playerLeave(tableDO, playerDO);
                    }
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

    public JoinResVO buyIn(AppUserDO userDO, BuyInReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("buy in，lock fail, userId={}", userDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, request.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("buy in，lock fail, tableId={}", request.getTableId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                TableDO tableDO = tableRepository.getById(request.getTableId());
                if (Objects.isNull(tableDO) || !tableDO.getAdminUserId().equals(userDO.getAdminUserId())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_NOT_EXIST);
                }

                if (tableDO.getCurPlayerNum().compareTo(tableDO.getTablePlayerNumLimit()) >= 0) { //坐满了
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_BUSI);
                }

                PlayerDO playerDO = playerRepository.getOrCreate(userDO);

                GamePlayerRelationDO relationDO = gamePlayerRelationRepository.getGamingByPlayerId(playerDO.getId());
                //判断是否已经存在进行中的其他对局(正在游戏中，未弃牌，则认定为在游戏中)
                if (null != relationDO && !BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.PLAYING_GAME);
                }
                //校验是否在之前的桌子玩
                this.checkPreTable(playerDO, request.getTableId());
                transactionTemplate.executeWithoutResult(transactionStatus -> {
                    if (!TableType.TURBO_DOLLAR.equalByCode(tableDO.getTableType())) { //快速模式无需校验
                        List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());
                        if (CollectionUtils.isNotEmpty(playerList)
                                && userRiskControlService.possibleCheating(RequestContext.getIp(), request.getLat(), request.getLng(),
                                playerList.stream().map(PlayerDO::getId).collect(Collectors.toList()))) {
                            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BUY_IN_FAIL);
                        }
                        //保存玩家记录
                        userRiskControlService.saveUserExt(playerDO, RequestContext.getIp(), request.getLat(), request.getLng());
                    }
                    TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
                    // 带入 并更新玩家信息
                    AssertUtils.isTrue(buyInAndTransBuys(playerDO, tableDO, tableRuleDO, request.getSeatNo(), request.getBuyInAmount())
                            , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);
                });

                HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
                tableAct.setAct(TableAction.BUY_IN.getCode());
                tableAct.setAmt(request.getBuyInAmount());
                tableAct.setAfterAmt(playerDO.getChipAmount());
                tableAct.setPlayerId(playerDO.getId());
                tableAct.setSeatNo(playerDO.getSeatNo());
                msgVO.getTableActList().add(tableAct);
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);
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
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userLogin.getId())) {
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
                GamePlayerRelationDO relationDO = gamePlayerRelationRepository.getGamingByPlayerId(playerDO.getId());
                //判断是否已经存在进行中的其他对局(正在游戏中，未弃牌，则认定为在游戏中)
                if (null != relationDO && !BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.PLAYING_GAME);
                }

                TableDO newTableDO = tableRepository.getById(request.getTableId());
                if (!newTableDO.getAdminUserId().equals(userLogin.getAdminUserId())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_NOT_EXIST);
                }
                HoldemTableActionMsgVO wssTableAct = null;
                Long oldTableId = null == playerDO.getTableId() ? -1L : playerDO.getTableId();
                //如果玩家已经在桌子上并且非游戏状态，则需要进行带出
                log.info("act view -> playerId={}, oldTableId={}, newTableId={}", playerDO.getId(), oldTableId, request.getTableId());
                if (oldTableId > 0 && PlayerStatus.statusCodeOnTable().contains(playerDO.getStatus())) {
                    log.info("act view -> player on table, playerId={}, oldTableId={}, newTableId={}", playerDO.getId(), oldTableId, request.getTableId());
                    if (oldTableId.compareTo(request.getTableId()) == 0) {
                        throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ALREADY_SIT_DOWN);
                    }
                    TableDO oldTable = tableRepository.getById(oldTableId);
                    if (null != oldTable) {
                        wssTableAct = holdemPlayerProcessor.playerLeaveTemp(oldTable, playerDO);
                    }
                }
                playerDO.setTableId(newTableDO.getId());
                playerDO.setStatus(PlayerStatus.VIEW.getCode());
                playerDO.setRoomType(newTableDO.getRoomType());
                playerRepository.updateById(playerDO);

                if (null != wssTableAct) {
                    //旧桌子发送离场消息
                    HoldemGameStageVO wssVO = new HoldemGameStageVO();
                    wssVO.getTableActList().add(wssTableAct);
                    wssFacade.send4HoldemByTableId(oldTableId, wssVO);
                }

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
        PlayerDO playerDO = playerRepository.getByUserId(userLogin.getId());

        // 新账号有可能出现没有 playerDO的情况
        if (Objects.isNull(playerDO)) {
            return new JoinResVO();
        }

        JoinResVO result = new JoinResVO();
        TableDO tableDO = tableRepository.getById(playerDO.getTableId());
        if (Objects.isNull(tableDO)) {
            return result;
        }

        // 快速场先不返回
        if (TableType.TURBO_DOLLAR.equalByCode(tableDO.getTableType())) {
            return result;
        }

        // 观战和离开不返回
        if (!PlayerStatus.statusCodeOnTable().contains(playerDO.getStatus())) {
            return result;
        }

        // 虽然开始游戏，但已经 fold 也不返回
        GamePlayerRelationDO relationDO = gamePlayerRelationRepository.getByUserIdAndGameStatus(userLogin.getId(), GameStatus.RUNNING.getCode());
        if (relationDO != null) {
            if (BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus())) {
                return result;
            }
        }

        result.setSuccess(true);
        result.setAlreadyJoinTableId(playerDO.getTableId());
        return result;
    }

    @Transactional(rollbackFor = Throwable.class)
    public BuyIncrResVO buyIncr(Long userId, BuyIncrReqVO request, boolean expireOp) {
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

                if (expireOp && null != gameActionExpireCache.get(request.getGameId().toString())) {
                    log.warn("redis expire key -> auto incr action, key exist, give up operation, gameId={}", request.getGameId());
                    return null;
                }

                HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(request.getGameId(), playerDO.getId());
                handlerBO.getRunningData().setIncrStatus(request.getIncrStatus());
                handlerBO.getRunningData().setAmount(request.getAmount());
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
    private boolean buyInAndTransBuys(PlayerDO playerDO, TableDO tableDO, TableRuleDO tableRuleDO, Integer seatNo, BigDecimal buyInAmount) {
        AssertUtils.notNull(tableRuleDO, IResponseStatusMsg.APIEnum.HOLDEM_TYPE_NOT_EXIST);
        WalletTypeEnum walletType = WalletTypeEnum.byCode(tableRuleDO.getWalletType());

        HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
        BigDecimal minAmt = null == tableRuleBO.getAnte() ? tableRuleBO.getBigBlindAmount() : tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
        minAmt = null == tableRuleBO.getGunAmount() ? minAmt : minAmt.add(tableRuleBO.getGunAmount());

        Long oldTableId = playerDO.getTableId() == null ? -1L : playerDO.getTableId();
        //只有坐在桌子上才算占用桌子人数
        oldTableId = PlayerStatus.statusCodeOnTable().contains(playerDO.getStatus()) ? oldTableId : -1L;

        if (minAmt.compareTo(playerDO.getChipAmount()) >= 0 || !TableType.TURBO_DOLLAR.equalByCode(tableDO.getTableType())) { //玩家剩余带入金额未达到最低支付标准，带入金额
            // 最小带入和最大带入判断
            AssertUtils.isTrue(tableRuleDO.getMinBuyInAmount().compareTo(buyInAmount) <= 0
                            && tableRuleDO.getMaxBuyInAmount().compareTo(buyInAmount) >= 0
                    , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);
            // 带入金额必须大于等于 0
            // 余额必须大于等于带入金额
            AssertUtils.isTrue(Objects.nonNull(buyInAmount) && buyInAmount.compareTo(BigDecimal.ZERO) > 0,
                    IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);

            BigDecimal balance = walletService.getBalance(playerDO.getUserId(), walletType);
            // 如果量不够，直接转换 (反正会回滚)
            if (balance.compareTo(buyInAmount) < 0) {
                walletFacade.exchangeTarget(playerDO.getUserId(), buyInAmount.subtract(balance), walletType);
            }
            boolean success = walletService.op(playerDO.getUserId(), walletType, WalletBizTypeEnum.BUY_IN, Strings.EMPTY, buyInAmount);
            if (success) {
                //布置Player的位置等初始化信息
                playerHelper.updatePlayerInfo(playerDO, tableDO, buyInAmount, seatNo, false);
                // 新增 Player动作
                playerActionHelper.createPlayerAction(null, playerDO, tableDO, buyInAmount, TableAction.BUY_IN, null);
                //新增带入统计
                AsyncUtils.execute(() -> holdemPlayerStatRepository.saveBuyInOutStat(tableDO.getAdminUserId(), tableDO.getId(),
                        playerDO.getId(), playerDO.getUserId(), tableDO.getWalletType(), buyInAmount, BigDecimal.ZERO));
            } else {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_OP_FAIL);
            }
        } else {
            //布置Player的位置等初始化信息
            playerHelper.updatePlayerInfo(playerDO, tableDO, null, seatNo, false);
        }

        //更新桌子当前用户信息
        Long newTableId = tableDO.getId();
        log.info("BuyIn -> currentPalyerNum, oldTableId={}, newTableId={}", oldTableId, newTableId);

        if (oldTableId.compareTo(newTableId) > 0) {
            tableRepository.subCurrentPlayerNum(oldTableId, 1);
            tableRepository.addCurrentPlayerNum(newTableId, 1);
        } else if (oldTableId.compareTo(newTableId) < 0) {
            tableRepository.addCurrentPlayerNum(newTableId, 1);
            if (oldTableId > 0) {
                tableRepository.subCurrentPlayerNum(oldTableId, 1);
            }
        }
        return true;
    }

    private void checkPreTable(PlayerDO playerDO, Long newTableId) {
        Long oldTableId = playerDO.getTableId() == null ? -1L : playerDO.getTableId();
        if (oldTableId < 0) {
            return;
        }
        if (PlayerStatus.LEAVE.equalByCode(playerDO.getStatus()) || PlayerStatus.VIEW.equalByCode(playerDO.getStatus())) {
            log.info("pre table is view or leave, ignore check, playerId={}, oldTableId={} newTableId={}", playerDO.getId(), oldTableId, newTableId);
        } else {
            TableDO oldTable = tableRepository.getById(oldTableId);
            if (!TableType.TURBO_DOLLAR.equalByCode(oldTable.getTableType()) && oldTableId.compareTo(newTableId) != 0) {
                log.info("pre table is sit dow or gaming, can not buy in, playerId={}, oldTableId={} newTableId={}", playerDO.getId(), oldTableId, newTableId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.IN_OTHER_TABLE);
            }
        }
    }

    public void changeSeat(AppUserDO userLogin, ChangeSeatReqVO reqVO) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userLogin.getId())) {
            if (!lock.getSuccess()) {
                log.warn("change seat，lock fail, userId={}", userLogin.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, reqVO.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("change seat，lock fail, tableId={}", reqVO.getTableId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getByUserId(userLogin.getId());

                if (reqVO.getSeatNo().equals(playerDO.getSeatNo())) {
                    log.warn("change seat -> the seat no has no change, curSeat={}, newSeat={}", playerDO.getSeatNo(), reqVO.getSeatNo());
                    return;
                }

                TableDO tableDO = tableRepository.getById(reqVO.getTableId());
                if (Objects.isNull(tableDO) || !tableDO.getId().equals(playerDO.getTableId())) {
                    // 如果没有id或者找不到桌子
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_NOT_EXIST);
                }

                if (tableDO.getCurPlayerNum().compareTo(tableDO.getTablePlayerNumLimit()) >= 0) { //坐满了
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_BUSI);
                }

                GamePlayerRelationDO relationDO = gamePlayerRelationRepository.getGamingByPlayerId(playerDO.getId());
                //如果正在对局且未弃牌，则不允许换座位
                if (null != relationDO && !BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.PLAYING_GAME);
                }

                List<PlayerDO> existPlayers = playerRepository.listOnTableByTableId(tableDO.getId());

                PlayerDO newSeatPlapyer = existPlayers.stream().filter(player -> player.getSeatNo().equals(reqVO.getSeatNo()))
                        .findAny().orElse(null);

                if (newSeatPlapyer != null) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SEAT_FAIL);
                }
                //更换座位
                PlayerDO updated = new PlayerDO();
                updated.setId(playerDO.getId());
                updated.setSeatNo(reqVO.getSeatNo());
                updated.setStatus(PlayerStatus.SIT_DOWN.getCode());
                playerRepository.updateById(updated);
                //发送wss消息
                HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
                tableAct.setAct(TableAction.CHANGE_SEAT.getCode());
                tableAct.setAmt(BigDecimal.ZERO);
                tableAct.setAfterAmt(playerDO.getChipAmount());
                tableAct.setPlayerId(playerDO.getId());
                tableAct.setSeatNo(updated.getSeatNo());
                msgVO.getTableActList().add(tableAct);
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }


    }
}
