package com.nt.model.req.admin;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableRequestVO", description = "桌子请求实体")
public class AdminHoldemTableRequestVO extends TableDO {
    @ApiModelProperty("桌子初始化规则模板ID")
    private Long ruleTemplateId;
    @ApiModelProperty("前注")
    private BigDecimal ante;
    @ApiModelProperty("下注限制时间 - 如不传默认15，前端可默认填15")
    private Integer betLimitTime=15;
    @ApiModelProperty("桌子人数限制")
    private Integer tablePlayerNumLimit;
}
