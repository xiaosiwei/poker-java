package com.nt.model.bo.game.holdem;

import com.nt.repository.game.domain.GamePlayerRelationDO;
import lombok.Data;

/**
 * @Author tutu
 * @Date 2024/7/3
 **/
@Data
public class HoldemGamePlayerRelationBO extends GamePlayerRelationDO {

    private HoldemGamePlayerBO playerBO;

}
