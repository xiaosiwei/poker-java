package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.model.query.HoldemTableRuleTemplateQueryParam;
import com.nt.repository.game.HoldemTableRuleTemplateRepository;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import com.nt.repository.game.mapper.HoldemTableRuleTemplateMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class HoldemTableRuleTemplateRepositoryImpl extends ServiceImpl<HoldemTableRuleTemplateMapper, HoldemTableRuleTemplateDO> implements HoldemTableRuleTemplateRepository {

    @Override
    public IPage<HoldemTableRuleTemplateDO> pageByParam(HoldemTableRuleTemplateQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<HoldemTableRuleTemplateDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(param.getId()), HoldemTableRuleTemplateDO::getId, param.getId());
        wrapper.eq(Objects.nonNull(param.getWalletType()), HoldemTableRuleTemplateDO::getWalletType, param.getWalletType());
        wrapper.eq(Objects.nonNull(param.getTableType()), HoldemTableRuleTemplateDO::getTableType, param.getTableType());
        wrapper.eq(Objects.nonNull(param.getTableScale()), HoldemTableRuleTemplateDO::getTableScale, param.getTableScale());

        IPage<HoldemTableRuleTemplateDO> pageParam = new Page<>(page, pageSize);
        return page(pageParam, wrapper);
    }

    @Override
    public List<HoldemTableRuleTemplateDO> listByTableTypeAndScale(Integer tableType, Integer tableScale) {
        LambdaQueryWrapper<HoldemTableRuleTemplateDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HoldemTableRuleTemplateDO::getTableType, tableType);
        wrapper.eq(HoldemTableRuleTemplateDO::getTableScale, tableScale);
        return list(wrapper);
    }
}
