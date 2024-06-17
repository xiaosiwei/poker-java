package com.nt.facade;

import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.beehive.MsgTypeEnum;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.PlayerHelper;
import com.nt.helper.TableHelper;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.req.game.CreateTableReqVO;
import com.nt.model.req.game.TableActionReqVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemTableActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserWalletService;
import com.nt.utils.AssertUtils;
import com.nt.utils.BeehiveUtils;
import com.nt.utils.ServletUtils;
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

@Service
public class TableFacade {
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private AppUserWalletService walletService;
    @Resource
    private WalletFacade walletFacade;
    @Resource
    private PlayerHelper playerHelper;
    @Resource
    private TableHelper tableHelper;
    @Resource
    private PlayerActionHelper playerActionHelper;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;
    @Resource
    private PlayerRepository playerRepository;

    @Transactional(rollbackFor = Throwable.class)
    public HoldemWssMsgVO buyIn(CreateTableReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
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

        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(tableDO.getId());
        // 校验钱包，并做好相应转换工作
        AssertUtils.isTrue(amountCheckAndTrans(userDO.getId(), tableRuleDO, request.getBuyInAmount())
                , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);
        // 先布置Player的位置等初始化信息
        PlayerDO playerDO = playerHelper.initPlayer(userDO.getId(), tableDO, request.getBuyInAmount());

        // 新增 Player动作
        playerActionHelper.createPlayerAction(playerDO.getId(), request.getBuyInAmount(), TableAction.BUY_IN, null);

        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.BUY_IN.getCode());
        tableAct.setAmt(request.getBuyInAmount());
        tableAct.setAfterAmt(request.getBuyInAmount());
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        msgVO.setTableAct(tableAct);
        //获取所有桌子上的player
        List<HoldemPlayerResVO> playerList = holdemPlayerProcessor.listPlayerResByGameId(playerDO.getGameId());
        if (CollectionUtils.isNotEmpty(playerList)) {
            SendMessageReqVO reqVO = new SendMessageReqVO();
            reqVO.setTableId(playerDO.getTableId());
            reqVO.setMsgType(MsgTypeEnum.GAME_HOLDEM);
            reqVO.setBody(msgVO);
            List<Long> toUserIds = playerList.stream().map(HoldemPlayerResVO::getUserId).collect(Collectors.toList());
            //发起者不用进行发送
            toUserIds.remove(playerDO.getUserId());
            reqVO.setToUserIds(toUserIds);
            BeehiveUtils.sendMsg(reqVO);
        }
        return msgVO;
    }

    /**
     * 暂时先放这，想不到有其它哪里需要具现化的逻辑
     * 1. 校验用户钱包与带入金额
     * 2. 校验带入金额与房间规则
     * 3. 校验用户钱包与房间规则
     * 4. 扣除带入部分 coin_balance
     * 5. 如果coin_balance不足，则先兑换成金币，再买入
     *
     * @param userId
     * @param tableRuleDO
     * @param buyInAmount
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

    public void leaveTable(TableActionReqVO reqVO) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        // 先初始化通用参数
        PlayerDO playerDO = playerRepository.getOneByUserIdAndGameId(userDO.getId(), reqVO.getTableId());
        if (null == playerDO) {
            return;
        }
        if (PlayerStatus.ONLINE.equalByCode(playerDO.getStatus())) {
            PlayerDO updated = new PlayerDO();
            updated.setId(playerDO.getId());
            updated.setMarkStatus(PlayerMarkStatus.LEAVE.getCode());
            playerRepository.updateById(updated);
        } else {
            TableDO tableDO = tableRepository.getById(reqVO.getTableId());
            SendMessageReqVO sendMessageReqVO = holdemPlayerProcessor.playerLeave(tableDO, playerDO);
            if (null != sendMessageReqVO) {
                BeehiveUtils.sendMsg(sendMessageReqVO);
            }
        }
    }
}
