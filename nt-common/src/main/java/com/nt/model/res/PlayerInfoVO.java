package com.nt.model.res;

import com.nt.repository.game.domain.PlayerDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "PlayerInfoVO", description = "玩家信息详情")
public class PlayerInfoVO extends PlayerDO {
}
