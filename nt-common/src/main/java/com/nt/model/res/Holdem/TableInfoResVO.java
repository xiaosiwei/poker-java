package com.nt.model.res.Holdem;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "TableInfoResVO", description = "桌子返回信息实体")
public class TableInfoResVO extends TableDO {

    @ApiModelProperty("桌子所有者昵称")
    private Long ownerUserNick;

    @ApiModelProperty("桌子所有者头像")
    private Long ownerUserAvatar;

    @ApiModelProperty("当前人数")
    private Integer curPlayerNum;

    @ApiModelProperty("桌子总支持人数")
    private Integer totalPlayer;

}
