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
     */
    private Integer roomType;
    /**
     * @see com.nt.common.enums.WalletTypeEnum
     */
    private Integer walletType;
}
