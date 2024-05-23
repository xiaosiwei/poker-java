package com.nt.repository.telegram.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface AppTelegramConfigMapper extends BaseMapper<AppTelegramConfigDO> {

    int updateDefaultUserId(@Param("id") Long id, @Param("defaultUserId") Long defaultUserId);

}
