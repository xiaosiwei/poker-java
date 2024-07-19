package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@ApiModel(value = "TableListReqVO", description = "查询桌子列表接口")
public class TableListReqVO {

    @ApiModelProperty("房间类型")
    private Integer roomType;

    @ApiModelProperty("钱包类型：1=USDT,2=金币")
    private Integer walletType;

    @ApiModelProperty("规模：1=微，2=小，3=中，4=大")
    private Integer gameScale;

    @ApiModelProperty("类型：1=松浪，2=暴击，3=快速，4=经典")
    private Integer tableType;

    @ApiModelProperty(("类型：1=松浪，2=暴击，3=快速，4=经典; 可传多个"))
    private List<Integer> tableTypes;
}
