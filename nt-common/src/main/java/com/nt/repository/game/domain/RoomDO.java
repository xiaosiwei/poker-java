package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_room")
public class RoomDO extends BaseDO {
    /**
     * @see com.nt.common.enums.game.RoomType
     * 房间类型: 德州、短牌、奥马哈
     */
    private Integer roomType;
    /**
     * @see com.nt.common.enums.WalletTypeEnum
     * 钱包类型: 钻石、金币、美金
     */
    private Integer walletType;
}
