package com.nt.facade;

import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.TableAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.PlayerHelper;
import com.nt.helper.TableHelper;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.req.game.BuyInCreateReqVO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.repository.game.RoomRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.*;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserWalletService;
import com.nt.utils.AssertUtils;
import com.nt.utils.ServletUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

@Service
public class TableFacade {
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private RoomRepository roomRepository;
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



    @Transactional(rollbackFor = Throwable.class)
    public Boolean buyIn(BuyInCreateReqVO request) {
        AppUserDO userDO = ServletUtils.getUserLogin();
        TableDO tableDO = tableRepository.getById(request.getTableId());
        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(tableDO.getId());
        RoomDO roomDO = roomRepository.getById(tableDO.getRoomId());

        // 校验钱包，并做好相应转换工作
        AssertUtils.isTrue(amountCheckAndTrans(userDO.getId(), tableRuleDO, roomDO, request.getBuyInAmount())
                , IResponseStatusMsg.APIEnum.GAME_BUYIN_AMOUNT_ERROR);

        if (Objects.isNull(tableDO)) {
            // 如果没有id或者找不到桌子，再确认一下密码桌
            if (StringUtils.isNotBlank(request.getPassword())) {
                tableDO = tableRepository.getByPassword(request.getPassword());
                if (Objects.isNull(tableDO)) {
                    tableDO = tableHelper.createTable(userDO.getId(), request.getPassword(), request.getTableRuleReqVO(), roomDO);
                }
            }
        }

        // 先布置Player的位置等初始化信息
        PlayerDO playerDO = playerHelper.initPlayer(userDO.getId(), tableDO, request.getBuyInAmount());

        // 新增 Player动作
        playerActionHelper.createPlayerAction(playerDO.getId(),null, request.getBuyInAmount(), TableAction.BUY_IN, null);

        return true;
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
    private boolean amountCheckAndTrans(Long userId, TableRuleDO tableRuleDO, RoomDO roomDO, BigDecimal buyInAmount) {

        AssertUtils.notNull(tableRuleDO, IResponseStatusMsg.APIEnum.HOLDEM_TYPE_NOT_EXIST);
        WalletTypeEnum walletType = WalletTypeEnum.byCode(roomDO.getWalletType());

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
}
