
package com.nt.model.dto;

import com.alibaba.fastjson2.JSON;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ApiModel(value = "D09OwnerConfig", description = "D09合约归属地址信息")
public class D09OwnerConfig {

    private String addr = "0x682c6DFC970D04c55Ce8D6cb1ad21199267390FE";

    private String privateKey = "521c6bbd1eaa6c814e1f970aee7099f39fec04daf3958e6d9012f638ca21b4c1";

}
