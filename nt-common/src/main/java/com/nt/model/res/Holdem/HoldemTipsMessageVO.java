package com.nt.model.res.Holdem;

import com.nt.model.res.BaseActionVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel(value = "HoldemNextActionVO", description = "WSS消息-下一个动作信息")
public class HoldemTipsMessageVO extends BaseActionVO {

    @ApiModelProperty("提示消息")
    private List<String> tips = new ArrayList<>();

}
