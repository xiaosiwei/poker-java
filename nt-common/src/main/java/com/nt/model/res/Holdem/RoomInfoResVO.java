package com.nt.model.res.Holdem;

import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class RoomInfoResVO extends TableDO {
    @ApiModelProperty("房间玩家")
    private List<HoldemPlayerResVO> players;
}
