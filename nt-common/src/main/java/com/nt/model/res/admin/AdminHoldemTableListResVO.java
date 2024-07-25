package com.nt.model.res.admin;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableListResVO", description = "桌子响应实体")
public class AdminHoldemTableListResVO extends TableDO {
    @ApiModelProperty("前注")
    private BigDecimal ante;
    @ApiModelProperty("下注限制时间 - 如不传默认15，前端可默认填15")
    private Integer betLimitTime;
    @ApiModelProperty("桌子规则 - 活动")
    private AdminHoldemTableRuleResVO tableRuleResVO;
}
