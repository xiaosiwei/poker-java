package com.nt.repository.galsses.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.galsses.GlassesRepository;
import com.nt.repository.galsses.domain.GlassesDO;
import com.nt.repository.galsses.mapper.GlassesMapper;
import com.nt.utils.RandomCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
@Slf4j
public class GlassesRepositoryImpl extends ServiceImpl<GlassesMapper, GlassesDO> implements GlassesRepository {


    @Override
    public String addMinutes(Long userId, LocalDateTime plusMinutes) {
        GlassesDO glassesDO = this.getByUserId(userId);
        if (null == glassesDO) {
            glassesDO = new GlassesDO();
            glassesDO.setSecret(RandomCodeUtils.genCode(32));
            glassesDO.setExpireTime(plusMinutes);
            glassesDO.setUserId(userId);
            this.save(glassesDO);
            return glassesDO.getSecret();
        } else {
            if (LocalDateTime.now().isBefore(glassesDO.getExpireTime())) {
                glassesDO.setSecret(RandomCodeUtils.genCode(32));
            }
            glassesDO.setExpireTime(plusMinutes);
            this.updateById(glassesDO);
            return glassesDO.getSecret();
        }
    }

    @Override
    public GlassesDO getByUserId(Long userId) {
        LambdaQueryWrapper<GlassesDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GlassesDO::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public GlassesDO getBySecret(String secret) {
        LambdaQueryWrapper<GlassesDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GlassesDO::getSecret, secret);
        return getOne(wrapper);
    }

    @Override
    public void removeByUserId(Long userId) {
        LambdaQueryWrapper<GlassesDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GlassesDO::getUserId, userId);
        remove(wrapper);
    }

    @Override
    public boolean check(Long userId, String secret) {
        return true;
//        GlassesDO glassesDO = this.getByUserId(userId);
//        return glassesDO != null && glassesDO.getSecret().equals(secret);
    }
}
