package com.nt.facade;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.ActionExpireCache;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.*;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.PlayerHelper;
import com.nt.helper.TableHelper;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.holdem.HoldemGameBO;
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
import com.nt.service.AppUserWalletService;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.ServletUtils;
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
    private ActionExpireCache actionExpireCache;

    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;

    public HoldemWssMsgVO playerAction(Long userId, PlayerActionReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("用户动作，加锁失败, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            PlayerDO playerDO = playerRepository.getByUserId(userId);

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, playerDO.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("用户动作，加锁失败, userId={}", userId);
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                GameDO gameDO = gameRepository.getById(request.getGameId());

                if (!GameStatus.RUNNING.equalByCode(gameDO.getStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.GAME_NOT_RUNNING);
                }
                HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
                if (!gameBO.getCurSeatNo().equals(playerDO.getSeatNo())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.NOT_YOUR_ROUND);
                }

                GamePlayerRelationDO relationDO = gamePlayerRelationRepository.getByPlayerIdAndGameId(playerDO.getId(), gameDO.getId());
                HoldemPlayerAction playerAction = HoldemPlayerAction.byCode(request.getPlayerAction());
                HoldemGameStageVO msgVO = null;
                switch (playerAction) {
                    case CHECK:
                        msgVO = holdemPlayerProcessor.check(playerDO, gameDO, relationDO);
                        break;
                    case FOLD:
                        msgVO = holdemPlayerProcessor.fold(playerDO, gameDO, relationDO);
                        break;
                    case CALL:
                    case RAISE:
                    case ALL_IN:
                        msgVO = holdemPlayerProcessor.bet(playerDO, relationDO, gameDO, request.getAmount(), playerAction);
                }
                //删除超时缓存
                actionExpireCache.remove(PlayerExpireAction.FOLD, gameDO.getId(), playerDO.getId());

                if (null != msgVO) {
                    //获取所有桌子上的player
                    List<PlayerDO> playerList = holdemPlayerProcessor.listAllByTableId(playerDO.getTableId());
                    if (CollectionUtils.isNotEmpty(playerList)) {
                        wssFacade.send4Holdem(gameDO.getTableId(), playerList, msgVO);
                    }
                    //发送离场消息
                    if (CollectionUtils.isNotEmpty(msgVO.getLeaveMsgList())) {
                        for (HoldemWssMsgVO leaveMsg : msgVO.getLeaveMsgList()) {
                            wssFacade.send4Holdem(gameDO.getTableId(), playerList, leaveMsg);
                        }
                    }
                }
                return msgVO;
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("未知异常", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    public HoldemReadyResVO ready(AppUserDO userDO, TableInfoReqVO request) {

        HoldemReadyResVO resVO = new HoldemReadyResVO(false, false);

        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("准备，加锁失败, userId={}", userDO.getId());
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
                    log.warn("加入游戏，加入失败，未成功获取到分布式锁!!!");
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.READY_FAIL);
                }

                TableDO tableDO = tableRepository.getById(request.getTableId());
                TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());

                if (!TableStatus.OPEN.equalByCode(tableDO.getStatus())) {
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_BUSI);
                }

                HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
                BigDecimal minAmt = tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());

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
                    // 桌上的游戏正在运行中
                    if (!TableStatus.RUNNING.equalByCode(tableDO.getStatus())) {
                        //开始游戏
                        tableHelper.startGame(tableDO, readyDTO);
                    }
                }
            }
            return resVO;
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("未知异常", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    @Transactional(rollbackFor = Throwable.class)
    public Boolean leaveTable(AppUserDO userDO, Long tableId) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("离场，加锁失败, userId={}", userDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId)) {
                if (!tableLock.getSuccess()) {
                    log.warn("离场，加锁失败, userId={}", userDO.getId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getByUserId(userDO.getId());
                if (null == playerDO) {
                    return true;
                }
                if (PlayerStatus.ONLINE.equalByCode(playerDO.getStatus())) {
                    PlayerDO updated = new PlayerDO();
                    updated.setId(playerDO.getId());
                    updated.setMarkStatus(PlayerMarkStatus.LEAVE.getCode());
                    playerRepository.updateById(updated);
                    return false;
                } else {
                    TableDO tableDO = tableRepository.getById(tableId);
                    HoldemWssMsgVO wssMsgVO = holdemPlayerProcessor.playerLeave(tableDO, playerDO);
                    wssFacade.send4HoldemByTableId(tableDO.getId(), wssMsgVO);
                    return true;
                }
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("未知异常", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    @Transactional(rollbackFor = Throwable.class)
    public JoinResVO buyIn(CreateTableReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId(), 2, 5)) {
            if (!lock.getSuccess()) {
                log.warn("带入，加锁失败, userId={}", userDO.getId());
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
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableDO.getId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("带入，加锁失败, tableId={}", tableDO.getId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                PlayerDO playerDO = playerRepository.getOrCreate(userDO);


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
                    log.warn("带入失败，没有找到可以用的座位号。tableId={}, userId={}", tableDO.getId(), playerDO.getUserId());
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
                msgVO.setTableAct(tableAct);
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);
                return new JoinResVO(true, null);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("未知异常", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }

    }

    public JoinResVO view(AppUserDO userLogin, TableInfoReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userLogin.getId(), 2, 5)) {
            if (!lock.getSuccess()) {
                log.warn("观战，加锁失败, userId={}", userLogin.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, request.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("观战，加锁失败, tableId={}", request.getTableId());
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

                playerHelper.updatePlayerInfo(playerDO, tableDO, null, null, true);
                return new JoinResVO(true, null);
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("未知异常", t);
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
                log.warn("用户动作，加锁失败, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            PlayerDO playerDO = playerRepository.getByUserId(userId);
            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, playerDO.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("用户动作，加锁失败, tableId={}", playerDO.getTableId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                GameDO gameDO = gameRepository.getById(request.getGameId());
                HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
                //游戏必须是进行中
                if (!GameStatus.RUNNING.equalByCode(gameDO.getStatus())) {
                    return new BuyIncrResVO(IncrStatus.ERROR.getCode());
                }
                //必须为购买保险中 && 必须为当前保险玩家 && 保险金额不能大于全险金额 && 可用带入额度足够
                if (!IncrStatus.BUYING.equalByCode(gameBO.getIncrStatus())
                        || !gameBO.getIncrPlayerId().equals(playerDO.getId())
                        || gameBO.getIncrAmount().compareTo(request.getAmount()) < 0
                        || playerDO.getChipAmount().compareTo(request.getAmount()) < 0) {
                    return new BuyIncrResVO(IncrStatus.ERROR.getCode());
                }
                gameBO.setIncrStatus(request.getIncrStatus());
                gameBO.setIncrAmount(request.getAmount());
                gameDO.setBizValue(JSON.toJSONString(gameBO));
                //更新玩家可用余额
                PlayerDO updated = new PlayerDO();
                updated.setChipAmount(playerDO.getChipAmount().subtract(request.getAmount()));
                updated.setId(playerDO.getId());
                playerRepository.updateById(updated);
                //轮次流转
                HoldemGameStageVO wssMsgVO = holdemPlayerProcessor.toNextStageAndUpdateDB(tableRepository.getById(gameDO.getTableId()), gameDO, gameBO, null, playerDO, BigDecimal.ZERO, null);
                HoldemIncrActionVO incrAct = new HoldemIncrActionVO();
                incrAct.setIncrStatus(request.getIncrStatus());
                incrAct.setSeatNo(playerDO.getSeatNo());
                incrAct.setPlayerId(playerDO.getId());
                wssMsgVO.setIncrAct(incrAct);
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), wssMsgVO);
                //删除超时缓存
                actionExpireCache.remove(PlayerExpireAction.NO_INCR, gameDO.getId(), playerDO.getId());
            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("未知异常", t);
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
