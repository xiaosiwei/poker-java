package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.mapper.TableMapper;
import com.nt.repository.game.mapper.TableRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class TableRepositoryImpl extends ServiceImpl<TableMapper, TableDO> implements TableRepository {

    @Override
    public TableDO getByPassword(String password) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableDO::getPassword, password);
        return getOne(wrapper);
    }

    @Override
    public TableDO getOneByTableNo(int tableNo) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableDO::getTableNo, tableNo);
        return getOne(wrapper);
    }
}
