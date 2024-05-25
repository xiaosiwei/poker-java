package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.user.domain.AppConfigDO;

public interface TableRuleRepository extends IService<TableRuleDO> {
    TableRuleDO getTableRuleByTableId(Long tableId);
}
