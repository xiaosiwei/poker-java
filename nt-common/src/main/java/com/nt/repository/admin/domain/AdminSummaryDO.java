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
    private Long totalMemberCount;
    @ApiModelProperty("新增会员数")
    private Long newMemberCount;

    // 充值统计
    @ApiModelProperty("美元入金")
    private BigDecimal totalDepositUSDT;
    @ApiModelProperty("金币兑入")
    private BigDecimal totalCoinExchange;
    @ApiModelProperty("美元兑入")
    private BigDecimal totalUSDTExchange;

    // 提现统计
    @ApiModelProperty("美元提现")
    private BigDecimal totalUSDTWithdraw;
    @ApiModelProperty("提现手续费收入")
    private BigDecimal totalFeeWithdraw;
    @ApiModelProperty("美元打款")
    private BigDecimal totalUSDTPayment;

    // 游戏金币汇总
    @ApiModelProperty("游戏总场次")
    private Long totalGameCountCoin;
    @ApiModelProperty("下注总金额")
    private BigDecimal totalBetAmountCoin;
    @ApiModelProperty("保险总收入(可能为负)")
    private BigDecimal insuranceProfitCoin;
    @ApiModelProperty("抽水收入")
    private BigDecimal totalDividendAmountCoin;
    @ApiModelProperty("直推分红")
    private BigDecimal totalReferDividendAmountCoin;
    @ApiModelProperty("代理分红")
    private BigDecimal totalAgentDividendAmountCoin;

    // 游戏美元汇总
    @ApiModelProperty("游戏总场次")
    private Long totalGameCountUSDT;
    @ApiModelProperty("下注总金额")
    private BigDecimal totalBetAmountUSDT;
    @ApiModelProperty("保险总收入(可能为负)")
    private BigDecimal insuranceProfitUSDT;
    @ApiModelProperty("抽水收入")
    private BigDecimal totalDividendAmountUSDT;
    @ApiModelProperty("直推分红")
    private BigDecimal totalReferDividendAmountUSDT;
    @ApiModelProperty("代理分红")
    private BigDecimal totalAgentDividendAmountUSDT;

    @ApiModelProperty("统计日期")
    private LocalDate summaryDay;
}
