package com.nt.repository.galsses;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.galsses.domain.GlassesDO;

import java.time.LocalDateTime;

public interface GlassesRepository extends IService<GlassesDO> {

    String addMinutes(Long userId, LocalDateTime plusMinutes);

    GlassesDO getByUserId(Long userId);

    GlassesDO getBySecret(String secret);

    void removeByUserId(Long userId);

    boolean check(Long userId, String secret);

}
