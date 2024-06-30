package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.dto.TableViewListDTO;
import com.nt.model.dto.PlayerGameViewDTO;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 存储用户观战信息：key=userId, value=tableId
 */
@Component
public class GameViewListCache extends HashCache<TableViewListDTO> {

    @Override
    protected String prefix() {
        return "TABLE:VIEW:LIST";
    }

    @Override
    protected Long timeout() {
        return null; //30分钟有效期
    }

    /**
     * 新增观战
     */
    public void addView(Long userId, Long playerId, Long tableId) {
        TableViewListDTO listDTO = this.get(tableId.toString());
        if (null == listDTO) {
            listDTO = new TableViewListDTO();
        }
        listDTO.getPlayerIds().add(playerId);
        listDTO.getUserIds().add(userId);
        this.put(tableId.toString(), listDTO);
    }

    /**
     * 退出观战
     */
    public void removeView(Long tableId, Long userId, Long playerId) {
        TableViewListDTO listDTO = this.get(tableId.toString());
        if (null == listDTO) {
            return;
        }
        listDTO.getUserIds().remove(userId);
        listDTO.getPlayerIds().remove(playerId);
        this.put(tableId.toString(), listDTO);
    }

    public Set<Long> viewPlayerIds(Long tableId){
        TableViewListDTO listDTO = this.get(tableId.toString());
        return null == listDTO ? new HashSet<>() : listDTO.getPlayerIds();
    }

    public Set<Long> viewUserIds(Long tableId){
        TableViewListDTO listDTO = this.get(tableId.toString());
        return null == listDTO ? new HashSet<>() : listDTO.getUserIds();
    }
}
