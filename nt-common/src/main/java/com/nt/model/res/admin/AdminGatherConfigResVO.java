package com.nt.model.res.admin;

import com.nt.repository.chain.domain.ChainGatherWalletDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGatherConfigResVO", description = "归集配置返回")
public class AdminGatherConfigResVO extends ChainGatherWalletDO {

}
