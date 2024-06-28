package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractTableBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class HoldemTableBO extends AbstractTableBO {
    /**
     * @see com.nt.common.enums.game.holdem.HoldemTableType
     */
    @ApiModelProperty("桌子类型")
    private Integer tableType;
    /**
     * @see com.nt.common.enums.game.TableScale
     */
    @ApiModelProperty("级别")
    private Integer tableScale;
    @ApiModelProperty("庄家位置")
    private Integer dealerPosition;
    @ApiModelProperty("小盲位置")
    private Integer smallBlindPosition;
    @ApiModelProperty("大盲位置")
    private Integer bigBlindPosition;
}
