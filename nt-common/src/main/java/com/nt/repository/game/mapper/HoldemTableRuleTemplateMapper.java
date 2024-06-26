package com.nt.repository.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;


@Repository
public interface HoldemTableRuleTemplateMapper extends BaseMapper<HoldemTableRuleTemplateDO> {
}
