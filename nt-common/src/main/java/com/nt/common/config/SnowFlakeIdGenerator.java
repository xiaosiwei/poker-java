package com.nt.common.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.nt.utils.SimpleSnowflake;
import org.springframework.stereotype.Component;

/**
 * @Author tutu
 * @Date 2024/5/5
 **/
@Component("idGenerator")
public class SnowFlakeIdGenerator implements IdentifierGenerator {

    @Override
    public Number nextId(Object entity) {
        return SimpleSnowflake.nextId();
    }
}
