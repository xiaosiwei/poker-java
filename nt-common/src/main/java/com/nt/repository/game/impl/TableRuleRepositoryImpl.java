package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.mapper.TableRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
@Slf4j
public class TableRuleRepositoryImpl extends ServiceImpl<TableRuleMapper, TableRuleDO> implements TableRuleRepository {

    @Override
    public TableRuleDO getTableRuleByTableId(Long tableId) {
        LambdaQueryWrapper<TableRuleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableRuleDO::getTableId, tableId);
        return getOne(wrapper);
    }

    @Override
    public List<TableRuleDO> listByTableIds(Collection<Long> tableIds) {
        LambdaQueryWrapper<TableRuleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(TableRuleDO::getTableId, tableIds);
        return list(wrapper);
    }
}
