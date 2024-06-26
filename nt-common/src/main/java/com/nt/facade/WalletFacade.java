package com.nt.facade;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.ChargeUsdtOrderBO;
import com.nt.model.bo.WithdrawChainOrderBO;
import com.nt.model.req.*;
import com.nt.model.res.ChargeUsdtOrderResVO;
import com.nt.model.res.CreateOrderResVO;
import com.nt.model.res.UserWalletVO;
import com.nt.model.res.WalletLogVO;
import com.nt.repository.admin.AdminChargeConfigRepository;
import com.nt.repository.admin.AdminWithdrawConfigRepository;
import com.nt.repository.admin.domain.AdminChargeConfigDO;
import com.nt.repository.admin.domain.AdminWithdrawConfigDO;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import com.nt.service.AppOrderService;
import com.nt.service.AppUserService;
import com.nt.service.AppUserWalletService;
import com.nt.service.ChainUserWalletService;
import com.nt.utils.AssertUtils;
import com.nt.utils.PasswordEncryptor;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class WalletFacade {
    @Resource
    private AppUserWalletService appUserWalletService;

    @Resource
    private AppOrderService appOrderService;

    @Resource
    private AppUserService appUserService;

    @Resource
    private ChainUserWalletService chargeWalletService;

    @Resource
    private AdminWithdrawConfigRepository adminWithdrawConfigRepository;

    @Resource
    private AdminChargeConfigRepository adminChargeConfigRepository;


    public List<WalletLogVO> walletLog(AppUserDO userLogin, WalletLogRequestVO requestVO) {
        List<AppUserWalletLogDO> logList = appUserWalletService.listWalletLog(userLogin.getId(),
                requestVO.getWalletType(), requestVO.getBizType(), 1, 100);

        List<WalletLogVO> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(logList)) {
            for (AppUserWalletLogDO record : logList) {
                WalletLogVO walletLogVO = WalletLogVO.builder()
                        .walletId(record.getWalletId())
                        .opAmount(record.getOpAmount())
                        .userId(record.getUserId())
                        .bizType(record.getBizType())
                        .walletType(record.getWalletType())
                        .beforeAmount(record.getBeforeAmount())
                        .afterAmount(record.getAfterAmount())
                        .walletTypeDesc(WalletTypeEnum.byCode(record.getWalletType()).name())
                        .walletType(record.getWalletType())
                        .bizId(buildBizId(record.getBizId(), record.getBizType()))
                        .remark(record.getRemark())
                        .bizTypeDesc(WalletBizTypeEnum.byCode(record.getBizType()).getMessage())
                        .createTime(record.getCreateTime())
                        .build();
                voList.add(walletLogVO);
            }
        }
        return voList;
    }

    private String buildBizId(String bizId, Integer bizType) {
        // TODO: 暂时返回空
        return StringUtils.EMPTY;
    }

    public UserWalletVO getInfo(AppUserDO userLogin) {
        UserWalletVO walletVO = new UserWalletVO();
        walletVO.setUsdtAmount(appUserWalletService.balance(userLogin.getId(), WalletTypeEnum.USDT));
        walletVO.setCoinAmount(appUserWalletService.balance(userLogin.getId(), WalletTypeEnum.COIN));
        return walletVO;
    }

    @Transactional(rollbackFor = Throwable.class)
    public CreateOrderResVO charge(AppUserDO userLogin, ChargeReqVO reqVO) {

        AdminChargeConfigDO configDO = adminChargeConfigRepository.getOneByAdminUserId(userLogin.getAdminUserId());

        if (!this.checkCharge(reqVO, configDO)) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.CHARGE_FAIL);
        }

        AppUserDO userInfo = appUserService.getById(userLogin.getId());
        ChainUserWalletDO walletDO = chargeWalletService.getByUserId(userInfo.getId(), ProtocolTypeEnum.byCode(reqVO.getProtocol()));

        ChargeUsdtOrderBO orderBO = new ChargeUsdtOrderBO();
        orderBO.setProtocol(reqVO.getProtocol());
        orderBO.setAddr(walletDO.getAddr());
        orderBO.setAmount(reqVO.getAmount());
        Long orderNo = appOrderService.createOrder(userLogin.getAdminUserId(), userLogin.getId(), userLogin.getId(), OrderChainType.CHARGE_USDT,
                "", walletDO.getAddr(), orderBO, OrderChainStatusEnum.WAIT_PAY, ProtocolTypeEnum.byCode(reqVO.getProtocol()));
        CreateOrderResVO orderResVO = new CreateOrderResVO();
        orderResVO.setOrder(orderNo);
        orderResVO.setChargeAddress(walletDO.getAddr());
        return orderResVO;
    }

    private boolean checkCharge(ChargeReqVO reqVO, AdminChargeConfigDO configDO) {
        if (ProtocolTypeEnum.ERC.equalByCode(reqVO.getProtocol())) {
            if (configDO.getErcEnable() != 1) {
                log.warn("当前充值渠道尚未开启ERC...");
                return false;
            }
        } else {
            if (configDO.getTrcEnable() != 1) {
                log.warn("当前充值渠道尚未开启TRC...");
                return false;
            }
        }

        if (reqVO.getAmount().compareTo(configDO.getMinAmountLimit()) < 0
                || reqVO.getAmount().compareTo(configDO.getMaxAmountLimit()) > 0) {
            log.warn("充值超过允许的充值金额范围， min={}, max={}, cur={}", configDO.getMinAmountLimit(), configDO.getMaxAmountLimit(), reqVO.getAmount());
            return false;
        }
        return true;
    }


    public List<ChargeUsdtOrderResVO> chargeList(AppUserDO userLogin) {
        List<ChainChainOrderDO> chainDOList = appOrderService.listByUserIdAndType(userLogin.getId(), OrderChainType.CHARGE_USDT,
                null, 100);
        if (CollectionUtils.isEmpty(chainDOList)) {
            return new ArrayList<>();
        }
        List<ChargeUsdtOrderResVO> resVOList = new ArrayList<>();
        for (ChainChainOrderDO orderChainDO : chainDOList) {
            ChargeUsdtOrderResVO resVO = new ChargeUsdtOrderResVO();
            resVO.setStatus(orderChainDO.getStatus());
            resVO.setId(orderChainDO.getId());
            resVO.setOrderNo(orderChainDO.getOrderNo());
            resVO.setOrderType(orderChainDO.getOrderType());
            resVO.setTransHash(orderChainDO.getTransHash());
            ChargeUsdtOrderBO orderBO = JSON.parseObject(orderChainDO.getBizParam(), ChargeUsdtOrderBO.class);
            resVO.setFromAddr(orderChainDO.getFromAddr());
            resVO.setToAddr(orderBO.getAddr());
            resVO.setAmount(orderBO.getAmount());
            resVO.setProtocol(orderBO.getProtocol());
            resVO.setCreateTime(orderChainDO.getCreateTime());
            resVOList.add(resVO);
        }
        return resVOList;
    }

    @Transactional(rollbackFor = Throwable.class)
    public void exchangeUsdt(Long userId, ExChargeReqVO reqVO) {
        AssertUtils.isTrue(reqVO.getAmount().compareTo(BigDecimal.ZERO) > 0, IResponseStatusMsg.APIEnum.WALLET_OP_FAIL);
        if (appUserWalletService.op(userId, WalletTypeEnum.COIN,
                WalletBizTypeEnum.COIN_2_USDT_4_C, Strings.EMPTY, reqVO.getAmount())) {
            BigDecimal usdtAmount = reqVO.getAmount().divide(this.getHL(), 4, RoundingMode.DOWN);
            if (appUserWalletService.op(userId, WalletTypeEnum.USDT,
                    WalletBizTypeEnum.COIN_2_USDT_4_U, Strings.EMPTY, usdtAmount)) {
                return;
            }
        }
        throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_OP_FAIL);
    }

    @Transactional(rollbackFor = Throwable.class)
    public void exchangeCoin(Long userId, ExChargeReqVO reqVO) {
        AssertUtils.isTrue(reqVO.getAmount().compareTo(BigDecimal.ZERO) > 0, IResponseStatusMsg.APIEnum.WALLET_OP_FAIL);
        if (appUserWalletService.op(userId, WalletTypeEnum.USDT,
                WalletBizTypeEnum.USDT_2_COIN_4_U, Strings.EMPTY, reqVO.getAmount())) {
            BigDecimal coinAmount = reqVO.getAmount().multiply(this.getHL());
            if (appUserWalletService.op(userId, WalletTypeEnum.COIN,
                    WalletBizTypeEnum.USDT_2_COIN_4_C, Strings.EMPTY, coinAmount)) {
                return;
            }
        }
        throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_OP_FAIL);
    }

    @Transactional
    public void exchangeTarget(Long userId, BigDecimal targetAmount, WalletTypeEnum targetWalletType) {
        switch (targetWalletType) {
            case COIN:
                // 先计算出目标值需要多少 coin，向上取整
                BigDecimal coinAmount = targetAmount.multiply(this.getHL()).setScale(4, RoundingMode.UP);
                exchangeUsdt(userId, new ExChargeReqVO(coinAmount));
                break;
            case USDT:
                // 先计算出目标值需要多少 USDT，向上取整
                BigDecimal usdtAmount = targetAmount.divide(this.getHL(), 4, RoundingMode.DOWN);
                exchangeCoin(userId, new ExChargeReqVO(usdtAmount));
        }
    }

    public BigDecimal getHL() {
        return BigDecimal.ZERO;
    }

    public void giveCoin(AppUserDO userLogin, GiveCoinReqVO reqVO) {

        if (BigDecimal.ZERO.compareTo(reqVO.getAmount()) >= 0) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }
        long id = SimpleSnowflake.nextId();
        if (appUserWalletService.op(userLogin.getId(), WalletTypeEnum.COIN,
                WalletBizTypeEnum.GIVE_COIN, Long.toString(id), reqVO.getAmount())) {
            if (appUserWalletService.op(reqVO.getUserId(), WalletTypeEnum.COIN,
                    WalletBizTypeEnum.RECV_COIN, Long.toString(id), reqVO.getAmount())) {
                return;
            }
        }
        throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_OP_FAIL);
    }

    @Transactional(rollbackFor = Throwable.class)
    public CreateOrderResVO withdraw(AppUserDO userLogin, WithdrawRequestVO reqVO) {

        AdminWithdrawConfigDO configDO = adminWithdrawConfigRepository.getOneByAdminUserId(userLogin.getAdminUserId());

        //提现规则校验
        if (!this.check(userLogin, reqVO, configDO)) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WITHDRAW_FAIL);
        }

        AppUserDO userDO = appUserService.getById(userLogin.getId());

        WalletTypeEnum walletType = WalletTypeEnum.byCode(reqVO.getWalletType());
        if (!WalletTypeEnum.USDT.equals(walletType)) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }

        if (!PasswordEncryptor.verifyPassword(reqVO.getPayPwd(), userDO.getPayPassword(), userDO.getSalt())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ERROR_PAY_PWD);
        }

        BigDecimal balance = appUserWalletService.getBalance(userLogin.getId(), walletType);

        if (balance.compareTo(reqVO.getAmount()) < 0) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_NOT_ENOUGH);
        }

        long bizId = SimpleSnowflake.nextId();

        if (appUserWalletService.op(userLogin.getId(), walletType, WalletBizTypeEnum.WITHDRAW, bizId + "", reqVO.getAmount())) {

            BigDecimal fee = this.calFee(reqVO, configDO);

            OrderChainStatusEnum status = reqVO.getAmount().compareTo(configDO.getNoAuditAmount()) > 0 ? OrderChainStatusEnum.WAIT_AUDIT : OrderChainStatusEnum.WAIT_SUBMIT;

            WithdrawChainOrderBO orderBO = new WithdrawChainOrderBO();
            orderBO.setAmount(reqVO.getAmount().subtract(fee)); //提现金额需要扣除掉手续费
            orderBO.setWalletType(walletType);
            orderBO.setRecptAddr(reqVO.getRecptAddr());

            String fromAddr = ProtocolTypeEnum.ERC.equalByCode(reqVO.getProtocol()) ? configDO.getErcAddr() : configDO.getTrcAddr();
            //所有的提现单都要先进行审核，审核后才可进入打款流程
            Long orderNo = appOrderService.createOrder(userLogin.getAdminUserId(), userLogin.getId(), userLogin.getId(),
                    OrderChainType.WITHDRAW_USDT, fromAddr, reqVO.getRecptAddr(), orderBO, status,
                    reqVO.getAmount(), fee, ProtocolTypeEnum.byCode(reqVO.getProtocol()));
            return new CreateOrderResVO(orderNo, "");
        } else {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_NOT_ENOUGH);
        }
    }

    private boolean check(AppUserDO userLogin, WithdrawRequestVO reqVO, AdminWithdrawConfigDO configDO) {

        if (ProtocolTypeEnum.TRC.equalByCode(reqVO.getProtocol()) && configDO.getTrcEnable() != 1) {
            log.warn("提现失败，当前尚未开启TRC通道");
            return false;
        }

        if (ProtocolTypeEnum.ERC.equalByCode(reqVO.getProtocol()) && configDO.getErcEnable() != 1) {
            log.warn("提现失败，当前尚未开启ERC通道");
            return false;
        }

        if (reqVO.getAmount().compareTo(configDO.getMinAmountLimit()) < 0 || reqVO.getAmount().compareTo(configDO.getMaxAmountLimit()) > 0) {
            log.warn("提现失败，提现金额超出限制");
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        Long orderTimes = appOrderService.countByUserId(userLogin.getId(), OrderChainType.WITHDRAW_USDT,
                now.with(LocalTime.MIN), now.with(LocalTime.MAX), null);
        if (orderTimes.compareTo(configDO.getDayTimesLimit().longValue()) <= 0) {
            log.warn("提现失败，当日提现次数已达上限!!!");
            return false;
        }
        return true;
    }

    private BigDecimal calFee(WithdrawRequestVO reqVO, AdminWithdrawConfigDO configDO) {
        if (reqVO.getAmount().compareTo(configDO.getFeeTypeChangeThreshold()) >= 0) {
            return reqVO.getAmount().multiply(configDO.getFeeRelative());
        } else {
            return configDO.getFeeFix();
        }
    }

    public AdminChargeConfigDO chargeConfig(AppUserDO userLogin) {
        AdminChargeConfigDO configDO = adminChargeConfigRepository.getOneByAdminUserId(userLogin.getAdminUserId());
        if (null != configDO) {
            configDO.setMark("");
            configDO.setVerifyUserName("");
        }
        return configDO;
    }
}
