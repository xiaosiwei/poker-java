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
        return 10 * 1000L; //5秒有效期
    }
}
