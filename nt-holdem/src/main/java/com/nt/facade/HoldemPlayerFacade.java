package com.nt.facade;

import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.cache.UserTableCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableAction;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.PlayerHelper;
import com.nt.helper.TableHelper;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.model.req.game.CreateTableReqVO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.TableInfoReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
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
    private UserTableCache userTableCache;

    public HoldemWssMsgVO playerAction(Long userId, PlayerActionReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userId)) {
            if (!lock.getSuccess()) {
                log.warn("用户动作，加锁失败, userId={}", userId);
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }

            AssertUtils.notNull(request.getGameId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            GameDO gameDO = gameRepository.getById(request.getGameId());
            PlayerDO playerDO = playerRepository.getOneByUserIdAndGameId(userId, gameDO.getId());
            HoldemPlayerAction playerAction = HoldemPlayerAction.byCode(request.getPlayerAction());

            try(AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, playerDO.getTableId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("用户动作，加锁失败, userId={}", userId);
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                //获取所有桌子上的player
                List<HoldemPlayerResVO> playerList = holdemPlayerProcessor.listPlayerResByTableId(playerDO.getTableId());
                HoldemGameStageVO msgVO = null;
                switch (playerAction) {
                    case CHECK:
                        msgVO = holdemPlayerProcessor.check(playerDO.getId());
                        break;
                    case FOLD:
                        msgVO = holdemPlayerProcessor.fold(playerDO.getId());
                        break;
                    case CALL:
                    case RAISE:
                    case ALL_IN:
                        msgVO = holdemPlayerProcessor.bet(playerDO, gameDO, request.getAmount(), playerAction);
                }

                if (null != msgVO) {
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
            log.error("未知异常", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    public HoldemReadyResVO ready(AppUserDO userDO, TableInfoReqVO request) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("准备，加锁失败, userId={}", userDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            HoldemReadyResVO resVO = new HoldemReadyResVO();
            Long tableId = request.getTableId();
            PlayerDO playerDO = playerRepository.getByUserIdAndTableId(userDO.getId(), tableId);

            TableDO tableDO = tableRepository.getById(request.getTableId());
            TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(tableDO.getId());

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableId)) {
                if (!tableLock.getSuccess()) {
                    log.warn("加入游戏，加入失败，未成功获取到分布式锁!!!");
                    return resVO;
                }
                HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
                BigDecimal minAmt = tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
                if (minAmt.compareTo(playerDO.getChipAmount()) >= 0) { //余额不足
                    PlayerDO updated = new PlayerDO();
                    updated.setId(playerDO.getId());
                    updated.setStatus(PlayerStatus.VIEW.getCode());
                    playerRepository.updateById(updated);
                    resVO.setNeedBuyIn(true);
                } else {
                    HoldemPlayerReadyDTO readyDTO = playerReadyCache.get(tableId.toString());
                    if (readyDTO == null) {
                        readyDTO = new HoldemPlayerReadyDTO(tableId);
                    }
                    readyDTO.getPlayerIds().add(playerDO.getId());
                    playerReadyCache.put(tableId.toString(), readyDTO);
                    long sitNum = playerRepository.countByStatus(tableId, PlayerStatus.SIT_DOWN.getCode());
                    if (readyDTO.getPlayerIds().size() >= sitNum) {
                        //开始游戏
                        tableHelper.startGame(tableDO, readyDTO);
                    }
                    //成功加入
                    resVO.setJoined(true);
                }
            }
            return resVO;
        } catch (Throwable t) {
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
                PlayerDO playerDO = playerRepository.getOneByUserIdAndTableId(userDO.getId(), tableId);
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
                    //解绑玩家 && 桌子关系
                    userTableCache.unbind(userDO.getId(), tableDO.getId());
                    //删除桌子ready缓存
                    playerReadyCache.remove(tableDO.getId(), playerDO.getId());
                    wssFacade.send4HoldemByTableId(tableDO.getId(), wssMsgVO);
                    return true;
                }
            }
        } catch (Throwable t) {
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
            Long bindTableId = userTableCache.get(userDO.getId());
            //判断用户是否已经存在对局
            JoinResVO resVO = new JoinResVO();
            if (bindTableId != null && bindTableId.compareTo(request.getTableId()) != 0) {
                resVO.setSuccess(false);
                resVO.setAlreadyJoinTableId(bindTableId);
                return resVO;
            }

            TableDO tableDO = tableRepository.getById(request.getTableId());
            if (Objects.isNull(tableDO)) {
                // 如果没有id或者找不到桌子，再确认一下密码桌
                if (StringUtils.isNotBlank(request.getPassword())) {
                    tableDO = tableRepository.getByPassword(request.getPassword());
                    if (Objects.isNull(tableDO)) {
                        tableDO = tableHelper.createTable(userDO.getId(), request.getPassword(), request.getTableRuleReqVO());
                    }
                }
            }

            try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableDO.getId())) {
                if (!tableLock.getSuccess()) {
                    log.warn("离场，加锁失败, userId={}", userDO.getId());
                    throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
                }
                TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(tableDO.getId());
                // 校验钱包，并做好相应转换工作
                AssertUtils.isTrue(amountCheckAndTrans(userDO.getId(), tableRuleDO, request.getBuyInAmount())
                        , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);
                // 先布置Player的位置等初始化信息
                PlayerDO playerDO = playerHelper.initPlayer(userDO.getId(), tableDO, request.getBuyInAmount());
                // 新增 Player动作
                playerActionHelper.createPlayerAction(playerDO.getId(), tableDO.getWalletType(), request.getBuyInAmount(), TableAction.BUY_IN, null);

                HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
                tableAct.setAct(TableAction.BUY_IN.getCode());
                tableAct.setAmt(request.getBuyInAmount());
                tableAct.setAfterAmt(request.getBuyInAmount());
                tableAct.setPlayerId(playerDO.getId());
                tableAct.setSeatNo(playerDO.getSeatNo());
                msgVO.setTableAct(tableAct);
                wssFacade.send4HoldemByTableId(playerDO.getTableId(), msgVO);
                //绑定桌子
                userTableCache.bind(playerDO.getUserId(), tableDO.getId());
                return resVO;
            }
        } catch (Throwable t) {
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
            Long bindTableId = userTableCache.get(userLogin.getId());
            if (bindTableId != null && bindTableId.compareTo(request.getTableId()) != 0) {
                return new JoinResVO(false, bindTableId);
            }
            TableDO tableDO = tableRepository.getById(request.getTableId());
            playerHelper.initPlayer(userLogin.getId(), tableDO, null, true);
            return new JoinResVO(true, null);
        } catch (Throwable t) {
            log.error("未知异常", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }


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

        BigDecimal balance = walletService.getBalance(userId, walletType);
        // 带入金额必须大于等于 0
        // 余额必须大于等于带入金额
        AssertUtils.isTrue(Objects.nonNull(buyInAmount) && buyInAmount.compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);

        // 如果量不够，直接转换 (反正会回滚)
        if (balance.compareTo(buyInAmount) < 0) {
            walletFacade.exchangeTarget(userId, buyInAmount.subtract(balance), walletType);
        }
        return walletService.op(userId, walletType, WalletBizTypeEnum.BUY_IN, Strings.EMPTY, buyInAmount);
    }

    public JoinResVO alreadyJoinTableId(AppUserDO userLogin) {
        JoinResVO resVO = new JoinResVO();
        resVO.setSuccess(false);
        resVO.setAlreadyJoinTableId(userTableCache.get(userLogin.getId()));
        return resVO;
    }
}
