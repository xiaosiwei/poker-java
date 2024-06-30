package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import org.springframework.stereotype.Component;


@Component
public class HoldemPlayerReadyCache extends HashCache<HoldemPlayerReadyDTO> {
    @Override
    protected String prefix() {
        return "GAME:HOLDEM";
    }

    @Override
    protected Long timeout() {
        return 24 * 60 * 60 * 1000L; //一天有效期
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

    public void resetBeginMatchMills(Long tableId) {
        HoldemPlayerReadyDTO readyDTO = this.get(tableId.toString());
        if (null != readyDTO) {
            readyDTO.setBeginMatchMills(System.currentTimeMillis());
            this.put(tableId.toString(), readyDTO);
        }
    }

}
