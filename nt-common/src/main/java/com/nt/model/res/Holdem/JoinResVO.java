package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/6/20
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "JoinResVO", description = "加入结果")
public class JoinResVO {

    @ApiModelProperty("是否成功")
    private Boolean success = true;

    @ApiModelProperty("已经加入的桌子ID，当 success=false时，需要使用该ID跳转到对应的桌子")
    private Long alreadyJoinTableId;



}
