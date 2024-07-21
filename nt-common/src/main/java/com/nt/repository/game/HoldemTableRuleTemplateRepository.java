package com.nt.repository.game;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.query.HoldemTableRuleTemplateQueryParam;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;

import java.util.List;

public interface HoldemTableRuleTemplateRepository extends IService<HoldemTableRuleTemplateDO> {
    IPage<HoldemTableRuleTemplateDO> pageByParam(HoldemTableRuleTemplateQueryParam param, Integer page, Integer pageSize);

    List<HoldemTableRuleTemplateDO> listByTableTypeAndScale(Integer tableType, Integer tableScale);
}
