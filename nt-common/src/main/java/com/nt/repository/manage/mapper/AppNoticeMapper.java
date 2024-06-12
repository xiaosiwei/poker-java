package com.nt.repository.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.manage.domain.AppNoticeDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import org.springframework.stereotype.Repository;


@Repository
public interface AppNoticeMapper extends BaseMapper<AppNoticeDO> {

}
