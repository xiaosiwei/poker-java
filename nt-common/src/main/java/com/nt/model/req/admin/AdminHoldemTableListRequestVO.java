package com.nt.model.req.admin;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableListRequestVO", description = "桌子列表请求实体")
public class AdminHoldemTableListRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("精确搜索桌子ID")
    private Long tableId;
    @ApiModelProperty("精确搜索房号")
    private Integer tableNo;
    @ApiModelProperty("模式")
    private Integer tableType;
    @ApiModelProperty("级别")
    private Integer tableScale;
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("钱包类型")
    private Integer walletType;
}
