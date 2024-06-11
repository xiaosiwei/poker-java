package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/6/11
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "TableResVO", description = "桌子信息")
public class HoldemTableListResVO extends TableInfoResVO {

    @ApiModelProperty("游戏规则配置")
    private HoldemTableRuleResVO ruleResVO;

}
