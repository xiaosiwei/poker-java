package com.nt.repository.admin.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_admin_summary")
public class AdminSummaryDO extends BaseDO {
    // 会员人数
    @ApiModelProperty("会员总数")
    private Long totalMemberCount = 0L;
    @ApiModelProperty("新增会员数")
    private Long newMemberCount = 0L;

    // 充值统计
    @ApiModelProperty("美元入金")
    private BigDecimal totalDepositUSDT = BigDecimal.ZERO;
    @ApiModelProperty("金币兑入")
    private BigDecimal totalCoinExchange = BigDecimal.ZERO;
    @ApiModelProperty("美元兑入")
    private BigDecimal totalUSDTExchange = BigDecimal.ZERO;

    // 提现统计
    @ApiModelProperty("美元提现")
    private BigDecimal totalUSDTWithdraw = BigDecimal.ZERO;
    @ApiModelProperty("提现手续费收入")
    private BigDecimal totalFeeWithdraw = BigDecimal.ZERO;
    @ApiModelProperty("美元打款")
    private BigDecimal totalUSDTPayment = BigDecimal.ZERO;

    // 游戏金币汇总
    @ApiModelProperty("游戏总场次")
    private Long totalGameCountCoin = 0L;
    @ApiModelProperty("下注总金额")
    private BigDecimal totalBetAmountCoin = BigDecimal.ZERO;
    @ApiModelProperty("保险总收入(可能为负)")
    private BigDecimal insuranceProfitCoin = BigDecimal.ZERO;
    @ApiModelProperty("抽水收入")
    private BigDecimal totalDividendAmountCoin = BigDecimal.ZERO;
    @ApiModelProperty("直推分红")
    private BigDecimal totalReferDividendAmountCoin = BigDecimal.ZERO;
    @ApiModelProperty("代理分红")
    private BigDecimal totalAgentDividendAmountCoin = BigDecimal.ZERO;

    // 游戏美元汇总
    @ApiModelProperty("游戏总场次")
    private Long totalGameCountUSDT = 0L;
    @ApiModelProperty("下注总金额")
    private BigDecimal totalBetAmountUSDT = BigDecimal.ZERO;
    @ApiModelProperty("保险总收入(可能为负)")
    private BigDecimal insuranceProfitUSDT = BigDecimal.ZERO;
    @ApiModelProperty("抽水收入")
    private BigDecimal totalDividendAmountUSDT = BigDecimal.ZERO;
    @ApiModelProperty("直推分红")
    private BigDecimal totalReferDividendAmountUSDT = BigDecimal.ZERO;
    @ApiModelProperty("代理分红")
    private BigDecimal totalAgentDividendAmountUSDT = BigDecimal.ZERO;

    @ApiModelProperty("统计日期")
    private LocalDate summaryDay;
}
