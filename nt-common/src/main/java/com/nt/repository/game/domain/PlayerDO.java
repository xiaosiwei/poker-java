package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.repository.base.BaseDO;
import com.nt.utils.HexUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_player")
public class PlayerDO extends BaseDO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("玩家性别：1=男，2=女")
    private Integer sex;

    @ApiModelProperty("玩家用户头像")
    private String avatar;

    @ApiModelProperty("玩家用户名称")
    private String name;

    @ApiModelProperty("用户入池可用额度")
    private BigDecimal chipAmount;

    @ApiModelProperty("用户入池总额度")
    private BigDecimal totalChipAmount;

    @ApiModelProperty("房间类型")
    private Integer roomType;

    @ApiModelProperty("玩家所在桌子ID")
    private Long tableId;

    @ApiModelProperty("座位号")
    private Integer seatNo;

    @ApiModelProperty("玩家状态：观战、坐下、游戏中、离开")
    private Integer status;

    @ApiModelProperty("标记玩家状态：离开桌子时使用")
    private Integer markStatus;

    public void toView() {
        this.seatNo = -1;
        this.status = PlayerStatus.VIEW.getCode();
    }

    public void clearBiz() {
        this.roomType = -1;
        this.tableId = -1L;
        this.seatNo = -1;
        this.status = PlayerStatus.LEAVE.getCode();
    }

    public Long getJoinedTableId() {
        //没有加入任何游戏、已经离开、仅观战中，则认为没有进行中的对局
        if (null == tableId || tableId.equals(-1L)
                || PlayerStatus.LEAVE.equalByCode(status) || PlayerStatus.VIEW.equalByCode(status)) {
            return null;
        }
        return tableId;
    }

    public String toSimpleString() {
        return "PlayerDO{" +
                ", chipAmount=" + chipAmount +
                ", totalChipAmount=" + totalChipAmount +
                ", roomType=" + roomType +
                ", tableId=" + tableId +
                ", seatNo=" + seatNo +
                ", status=" + status +
                ", markStatus=" + markStatus +
                '}';
    }

    public boolean hasChanged() {
        return !HexUtils.md5Hex(this.toSimpleString()).equals(this.getDataMd5());
    }
}
