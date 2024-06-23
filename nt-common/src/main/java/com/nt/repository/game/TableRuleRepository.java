package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.user.domain.AppConfigDO;

import java.util.Collection;
import java.util.List;

public interface TableRuleRepository extends IService<TableRuleDO> {
    TableRuleDO getTableRuleByTableId(Long tableId);

    List<TableRuleDO> listByTableIds(Collection<Long> tableIds);
}
