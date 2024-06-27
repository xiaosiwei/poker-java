package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.user.domain.AppConfigDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface TableRuleRepository extends IService<TableRuleDO> {
    Map<Long, TableRuleDO> mapByIds(List<Long> ids);
}
