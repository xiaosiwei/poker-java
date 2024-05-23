package com.nt.facade;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nt.common.enums.*;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.ChargeUsdtOrderBO;
import com.nt.model.bo.WithdrawChainOrderBO;
import com.nt.model.req.*;
import com.nt.model.res.*;
import com.nt.repository.wallet.domain.AppChargeWalletDO;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import com.nt.service.AppChargeWalletService;
import com.nt.service.AppOrderService;
import com.nt.service.AppUserService;
import com.nt.service.AppUserWalletService;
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
    private AppChargeWalletService chargeWalletService;


    public List<WalletLogVO> walletLog(AppUserDO userLogin, WalletLogRequestVO requestVO) {
        List<AppUserWalletLogDO> logList = appUserWalletService.listWalletLog(userLogin.getId(),
                requestVO.getWalletType(), requestVO.getBizType(),1, 100);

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
        AppUserDO userInfo = appUserService.getById(userLogin.getId());
        AppChargeWalletDO walletDO = chargeWalletService.getByUserId(userInfo.getId(), ProtocolTypeEnum.byCode(reqVO.getProtocol()));

        ChargeUsdtOrderBO orderBO = new ChargeUsdtOrderBO();
        orderBO.setProtocol(reqVO.getProtocol());
        orderBO.setAddr(walletDO.getAddr());
        orderBO.setAmount(reqVO.getAmount());
        Long orderNo = appOrderService.createOrder(userLogin.getId(), userLogin.getId(), OrderChainType.CHARGE_USDT,
                "", walletDO.getAddr(), orderBO, OrderChainStatusEnum.WAIT_PAY);
        CreateOrderResVO orderResVO = new CreateOrderResVO();
        orderResVO.setOrder(orderNo);
        orderResVO.setChargeAddress(walletDO.getAddr());
        return orderResVO;
    }

    public List<ChargeUsdtOrderResVO> chargeList(AppUserDO userLogin) {
        List<AppOrderChainDO> chainDOList = appOrderService.listByUserIdAndType(userLogin.getId(), OrderChainType.CHARGE_USDT,
                null, 100);
        if (CollectionUtils.isEmpty(chainDOList)) {
            return new ArrayList<>();
        }
        List<ChargeUsdtOrderResVO> resVOList = new ArrayList<>();
        for (AppOrderChainDO orderChainDO : chainDOList) {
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

    public BigDecimal getHL(){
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
            WithdrawChainOrderBO orderBO = new WithdrawChainOrderBO();
            orderBO.setAmount(reqVO.getAmount());
            orderBO.setWalletType(walletType);
            orderBO.setProtocolType(ProtocolTypeEnum.byCode(reqVO.getProtocol()));
            orderBO.setRecptAddr(reqVO.getRecptAddr());
            //所有的提现单都要先进行审核，审核后才可进入打款流程
            Long orderNo = appOrderService.createOrder(userLogin.getId(), userLogin.getId(), OrderChainType.WITHDRAW_USDT,
                    "", reqVO.getRecptAddr(), orderBO, OrderChainStatusEnum.WAIT_AUDIT);
            return new CreateOrderResVO(orderNo, "");
        } else {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_NOT_ENOUGH);
        }
    }
}
