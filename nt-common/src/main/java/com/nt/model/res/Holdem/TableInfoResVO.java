package com.nt.model.res.Holdem;

import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "TableInfoResVO", description = "桌子返回信息实体")
public class TableInfoResVO extends TableDO {

}
