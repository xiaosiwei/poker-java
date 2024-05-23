package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.mapper.TableRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class TableRuleRepositoryImpl extends ServiceImpl<TableRuleMapper, TableRuleDO> implements TableRuleRepository {

}
