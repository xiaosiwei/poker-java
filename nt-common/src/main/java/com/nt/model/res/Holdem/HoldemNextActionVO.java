package com.nt.model.res.Holdem;

import com.nt.model.res.BaseActionVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "HoldemNextActionVO", description = "WSS消息-下一个动作信息")
public class HoldemNextActionVO extends BaseActionVO {

    @ApiModelProperty("动作所属玩家ID")
    private Long playerId;

    @ApiModelProperty("动作所属座位号")
    private Integer seatNo;

    @ApiModelProperty("可选的动作列表")
    private List<Integer> acts;

    @ApiModelProperty("加注金额推荐列表")
    private List<RaiseItem> raises;

    @ApiModelProperty("跟注金额")
    private BigDecimal callAmount;

    @Data
    public static class RaiseItem {

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("实际金额")
        private BigDecimal amt;

        @ApiModelProperty("是否启用")
        private boolean enable;

    }

}
