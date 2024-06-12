package com.nt.utils;

import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import org.springframework.beans.BeanUtils;

/**
 * @Author tutu
 * @Date 2024/6/12
 **/
public class TableUtils {

    public static HoldemTableRuleResVO buildTableRuleRes(TableRuleDO tableRuleDO) {
        HoldemTableRuleResVO result = new HoldemTableRuleResVO();
        BeanUtils.copyProperties(result, tableRuleDO);
        HoldemTableRuleBO ruleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
        result.setBigBlindAmount(ruleBO.getBigBlindAmount());
        result.setSmallBlindAmount(ruleBO.getSmallBlindAmount());
        result.setAnte(ruleBO.getAnte());
        result.setMinBetAmount(ruleBO.getMinBetAmount());
        result.setMaxBetAmount(ruleBO.getMaxBetAmount());
        ruleBO.setMinRaiseAmount(ruleBO.getMinRaiseAmount());
        return result;
    }

}
