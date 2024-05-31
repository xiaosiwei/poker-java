package com.nt.model.res.Holdem;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "TableInfoResVO", description = "桌子返回信息实体")
public class TableInfoResVO extends TableDO {

}
