package com.nt.controller;

import com.nt.common.filter.AuthRequired;
import com.nt.facade.WalletFacade;
import com.nt.model.req.*;
import com.nt.model.res.ChargeUsdtOrderResVO;
import com.nt.model.res.CreateOrderResVO;
import com.nt.model.res.UserWalletVO;
import com.nt.model.res.WalletLogVO;
import com.nt.repository.admin.domain.AdminChargeConfigDO;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Slf4j
@RestController
@RequestMapping("/api/wallet")
@Api(value = "钱包相关接口", tags = "User")
public class WalletController {

    @Resource
    private WalletFacade walletFacade;

    @PostMapping("/info")
    @ApiOperation(value = "钱包信息")
    @AuthRequired
    public UserWalletVO getWalletInfo() {
        return walletFacade.getInfo(ServletUtils.getUserLogin());
    }

    @PostMapping("/charge/config")
    @ApiOperation(value = "充值配置")
    @AuthRequired
    public AdminChargeConfigDO chargeConfig() {
        return walletFacade.chargeConfig(ServletUtils.getUserLogin());
    }

    @PostMapping("/charge")
    @ApiOperation(value = "充值")
    @AuthRequired
    public CreateOrderResVO charge(@RequestBody ChargeReqVO reqVO) {
        return walletFacade.charge(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/charge/list")
    @ApiOperation(value = "充值历史（返回最近的100条数据）")
    @AuthRequired
    public List<ChargeUsdtOrderResVO> chargeList() {
        return walletFacade.chargeList(ServletUtils.getUserLogin());
    }

    @PostMapping("/coin/to/usdt")
    @ApiOperation(value = "兑换(金币兑换USDT)")
    @AuthRequired
    public void exchangeUsdt(@RequestBody ExChargeReqVO reqVO) {
        walletFacade.exchangeUsdt(ServletUtils.getUserLogin().getId(), reqVO);
    }

    @PostMapping("/usdt/to/coin")
    @ApiOperation(value = "兑换(USDT兑换金币)")
    @AuthRequired
    public void exchangeCoin(@RequestBody ExChargeReqVO reqVO) {
        walletFacade.exchangeCoin(ServletUtils.getUserLogin().getId(), reqVO);
    }

    @PostMapping("/give/coin")
    @ApiOperation(value = "赠送金币")
    @AuthRequired
    public void giveCoin(@RequestBody GiveCoinReqVO reqVO) {
        walletFacade.giveCoin(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/log")
    @ApiOperation(value = "钱包日志")
    @AuthRequired
    public List<WalletLogVO> getLog(@RequestBody WalletLogRequestVO reqVO) {
        return walletFacade.walletLog(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/withdraw")
    @ApiOperation(value = "提现")
    @AuthRequired
    public CreateOrderResVO withdraw(@RequestBody WithdrawRequestVO reqVO) {
        return walletFacade.withdraw(ServletUtils.getUserLogin(), reqVO);
    }

}
