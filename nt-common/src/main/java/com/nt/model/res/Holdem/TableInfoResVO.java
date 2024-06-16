package com.nt.model.res.Holdem;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "TableInfoResVO", description = "桌子返回信息实体")
public class TableInfoResVO extends TableDO {

    @ApiModelProperty("桌子所有者昵称")
    private String ownerName;

    @ApiModelProperty("桌子所有者头像")
    private String ownerAvatar;

    @ApiModelProperty("当前信息对应最新消息序列号")
    private Long msgSerialNo;

}
