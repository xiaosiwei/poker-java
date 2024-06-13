package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.repository.user.domain.AppUserDO;
import org.springframework.stereotype.Component;


@Component
public class AdminAuthCache extends HashCache<AdminTokenDTO> {
    @Override
    protected String prefix() {
        return "ADMINAUTH:";
    }

    @Override
    protected Long timeout() {
        return 3 * 24 * 60 * 60 * 1000L; //三天有效期
    }

}
