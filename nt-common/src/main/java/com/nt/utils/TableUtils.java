package com.nt.utils;

import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.domain.TableRuleDO;
import org.springframework.beans.BeanUtils;

/**
 * @Author tutu
 * @Date 2024/6/12
 **/
public class TableUtils {

    public static HoldemTableRuleResVO buildTableRuleRes(TableRuleDO tableRuleDO) {
        HoldemTableRuleResVO result = new HoldemTableRuleResVO();
        BeanUtils.copyProperties(tableRuleDO, result);
        HoldemTableRuleBO ruleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
        result.setBigBlindAmount(ruleBO.getBigBlindAmount());
        result.setSmallBlindAmount(ruleBO.getSmallBlindAmount());
        result.setAnte(ruleBO.getAnte());
        result.setGunAmount(ruleBO.getGunAmount());
        result.setMinRaiseAmount(ruleBO.getMinRaiseAmount());
        result.setMaxRaiseAmount(ruleBO.getMaxRaiseAmount());
        return result;
    }

}
