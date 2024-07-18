package com.nt.model.bo.game;

import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.model.res.BaseActionVO;
import com.nt.model.res.Holdem.HoldemGameStageVO;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/7/6
 **/
@Data
public class HoldemActionRuntimeBO {

    private HoldemPlayerAction playerAction;

    private BigDecimal amount;

    //初始化为新对象
    private HoldemGameStageVO wssVO = new HoldemGameStageVO();

    //是否修改座位号
    private Boolean changeNextRoundStart = false;

    //是否结束游戏
    private boolean closeGame = false;

    //是否需要购买保险
    private boolean needIncr = false;

    private Integer incrStatus;

    //前动作位置
    private Integer preActSeatNo;

}
