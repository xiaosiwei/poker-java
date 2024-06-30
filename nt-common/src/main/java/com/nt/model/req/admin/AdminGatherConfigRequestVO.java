package com.nt.model.req.admin;

import com.nt.repository.chain.domain.ChainGatherWalletDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGatherConfigResVO", description = "归集配置返回")
public class AdminGatherConfigRequestVO extends ChainGatherWalletDO {

}
