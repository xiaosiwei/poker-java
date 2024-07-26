package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.utils.AsyncUtils;
import org.springframework.stereotype.Component;


@Component
public class HoldemPlayerReadyCache extends HashCache<HoldemPlayerReadyDTO> {
    @Override
    protected String prefix() {
        return "GAME:HOLDEM";
    }

    @Override
    protected Long timeout() {
        return 60 * 60L * 1000L; //一个小时有效期
    }

    public HoldemPlayerReadyDTO addPlayer(Long tableId, Long playerId) {
        HoldemPlayerReadyDTO readyDTO = this.get(tableId.toString());
        if (readyDTO == null) {
            readyDTO = new HoldemPlayerReadyDTO(tableId);
        }
        readyDTO.getPlayerIds().add(playerId);
        this.put(tableId.toString(), readyDTO);
        return readyDTO;
    }

    public void remove(Long tableId, Long playerId) {
        HoldemPlayerReadyDTO readyDTO = this.get(tableId.toString());
        if (null != readyDTO && null != readyDTO.getPlayerIds() && readyDTO.getPlayerIds().contains(playerId)) {
            readyDTO.getPlayerIds().remove(playerId);
            this.put(tableId.toString(), readyDTO);
        }
    }

    public void remove(Long tableId) {
        HoldemPlayerReadyDTO readyDTO = this.get(tableId.toString());
        if (null != readyDTO) {
            super.remove(tableId.toString());
            //每次移除缓存的同时，尝试清理过期的缓存
            AsyncUtils.execute(super::clearExpireKey);
        }
    }

    public void resetBeginMatchMills(Long tableId) {
        HoldemPlayerReadyDTO readyDTO = this.get(tableId.toString());
        if (null != readyDTO) {
            readyDTO.setBeginMatchMills(System.currentTimeMillis());
            this.put(tableId.toString(), readyDTO);
        }
    }

}
