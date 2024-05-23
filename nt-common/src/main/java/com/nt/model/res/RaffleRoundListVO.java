package com.nt.model.res;

import com.nt.common.enums.RaffleRoundStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "RaffleRoundListVO", description = "开奖轮次列表")
public class RaffleRoundListVO {

    private Long id;

    @ApiModelProperty("轮次所属时间，格式: yyyy-MM-dd HH:mm")
    private String roundTime;

    @ApiModelProperty("开奖批次，默认从1开始递增")
    private Long roundNo;

    @ApiModelProperty("原始结果HASH，当前采用定时交易的HASH")
    private String originResult;

    @ApiModelProperty("原始结果转换后的具体开奖结果")
    private String finalResult;

    @ApiModelProperty("开奖结果")
    private List<RoundResultMatchVO> codeList;

    /**
     * @see RaffleRoundStatusEnum
     */
    @ApiModelProperty("状态：0=开奖中，2=开奖完成")
    private Integer status;

    @ApiModelProperty("是否已经领奖：true=已领奖，false=未领奖")
    private boolean alreadyClaim;

    @ApiModelProperty("最大可领奖时间")
    private LocalDateTime maxClaimTime;

    @ApiModelProperty("激活用户数")
    private Long activeNum;

    @ApiModelProperty("命中一位")
    private Long matchOne;

    @ApiModelProperty("命中两位")
    private Long matchTwo;

    @ApiModelProperty("命中三位")
    private Long matchThree;

    @ApiModelProperty("命中四位")
    private Long matchFour;

    @ApiModelProperty("命中五位")
    private Long matchFive;

    @ApiModelProperty("命中六位")
    private Long matchSix;

    @ApiModelProperty("奖池金额")
    private BigDecimal poolAmount;

}
