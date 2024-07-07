package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.nt.repository.base.BaseDO;
import com.nt.utils.HexUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_info")
public class GameDO extends BaseDO {
    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("钱包类型")
    private Integer walletType;
    /**
     * @see com.nt.common.enums.game.GameStatus
     */
    @ApiModelProperty("游戏状态")
    private Integer status;
    @ApiModelProperty("业务数据")
    private String bizValue;

    public String toSimpleString() {
        return "GameDO{" +
                ", status=" + status +
                ", bizValue='" + bizValue + '\'' +
                '}';
    }

    public boolean hasChanged() {
        return !HexUtils.md5Hex(this.toSimpleString()).equals(getDataMd5());
    }
}
