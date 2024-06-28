package com.nt.model.query;

import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel(value = "TableQueryParam", description = "数据库请求参数")
public class TableQueryParam extends TableDO {

}
