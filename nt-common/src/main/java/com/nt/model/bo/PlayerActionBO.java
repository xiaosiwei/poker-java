package com.nt.model.bo;

import com.nt.repository.game.domain.PlayerActionDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PlayerActionBO<T> extends PlayerActionDO {

    @ApiModelProperty("业务对象")
    private T actionBO;
}
