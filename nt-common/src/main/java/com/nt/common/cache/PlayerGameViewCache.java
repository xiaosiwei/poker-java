package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.dto.PlayerGameViewDTO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

/**
 * 存储用户观战信息
 */
@Component
public class PlayerGameViewCache extends HashCache<PlayerGameViewDTO> {

    @Resource
    private GameViewListCache gameViewListCache;

    @Override
    protected String prefix() {
        return "PLAYER:TABLE:VIEW";
    }

    @Override
    protected Long timeout() {
        return null; //30分钟有效期
    }

    /**
     * 新增观战
     */
    public void addView(Long userId, Long playerId, Long tableId) {
        PlayerGameViewDTO viewDTO = this.get(userId.toString());
        if (null != viewDTO) {
            //退出之前观战的游戏
            gameViewListCache.removeView(tableId, userId, playerId);
        } else {
            viewDTO = new PlayerGameViewDTO();
        }
        viewDTO.setPlayerId(playerId);
        viewDTO.setTableId(tableId);
        this.put(userId.toString(), viewDTO);
        //桌子新增观战
        gameViewListCache.addView(userId, playerId, tableId);
    }

    /**
     * 退出观战
     */
    public void removeView(Long userId) {
        PlayerGameViewDTO viewDTO = this.get(userId.toString());
        if (null != viewDTO) {
            //退出之前观战的游戏
            gameViewListCache.removeView(viewDTO.getTableId(), userId, viewDTO.getPlayerId());
        }
        this.remove(userId.toString());
    }

    public Set<Long> viewPlayerIds(Long tableId) {
        return gameViewListCache.viewPlayerIds(tableId);
    }

    public Set<Long> viewUserIds(Long tableId) {
        return gameViewListCache.viewUserIds(tableId);
    }

    public Long getViewTableId(Long userId) {
        PlayerGameViewDTO viewDTO = this.get(userId.toString());
        return null == viewDTO ? null : viewDTO.getTableId();
    }
}
