package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CreateTableReqVO", description = "进桌请求实体")
public class CreateTableReqVO extends PwdBuyInReqVO {

    @ApiModelProperty("规则 - 自定义房间时可用")
    private TableRuleReqVO tableRuleReqVO;

    @ApiModelProperty("是否需要开通密码房")
    private Boolean needPassword;

}
