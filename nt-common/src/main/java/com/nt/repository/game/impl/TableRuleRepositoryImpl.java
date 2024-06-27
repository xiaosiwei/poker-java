package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.mapper.TableRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class TableRuleRepositoryImpl extends ServiceImpl<TableRuleMapper, TableRuleDO> implements TableRuleRepository {

    @Override
    public Map<Long, TableRuleDO> mapByIds(List<Long> ids) {
        List<TableRuleDO> tableRuleDOS = listByIds(ids);
        if (CollectionUtils.isEmpty(tableRuleDOS)) {
            return Maps.newHashMap();
        }

        return tableRuleDOS.stream().collect(Collectors.toMap(TableRuleDO::getId, Function.identity()));
    }
}
