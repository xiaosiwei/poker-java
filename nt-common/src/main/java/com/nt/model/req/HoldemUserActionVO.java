package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "HoldemUserActionVO", description = "德州用户行为(创建房间、入池、退池等，需要和Player区分开)")
public class HoldemUserActionVO {

}
