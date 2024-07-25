package com.nt.model.bo;

import com.nt.common.enums.game.holdem.PlayerExpireAction;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ActionExpireBO {

    private PlayerExpireAction action;

    private Long actionId;

    private Long gameId;

    private Long playerId;

}
