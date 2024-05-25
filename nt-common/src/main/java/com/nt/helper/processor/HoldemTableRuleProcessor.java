package com.nt.helper.processor;

import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.req.game.holdem.HoldemTableRuleBizReqVO;
import com.nt.model.req.game.TableRuleReqVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class HoldemTableRuleProcessor implements ITableRuleProcessor {

    @Resource
    private TableRuleRepository tableRuleRepository;

    @Override
    public TableRuleDO initBizValue(TableRuleDO tableRuleDO, TableRuleReqVO tableRuleReqVO) {
        AssertUtils.isTrue(tableRuleReqVO.getTablePlayerNumLimit() > 1 && tableRuleReqVO.getTablePlayerNumLimit() < 9,
                IResponseStatusMsg.APIEnum.GAME_RULE_INVALID);

        HoldemTableRuleBizReqVO tableRuleBiz = tableRuleReqVO.getHoldemTableRule();
        AssertUtils.notNull(tableRuleBiz, IResponseStatusMsg.APIEnum.GAME_RULE_INVALID);

        HoldemTableRuleBO bizBO = new HoldemTableRuleBO();
        bizBO.setAnte(tableRuleBiz.getAnte());
        bizBO.setSmallBlindAmount(tableRuleBiz.getSmallBlindAmount());
        bizBO.setBigBlindAmount(tableRuleBiz.getBigBlindAmount());
        bizBO.setMinBetAmount(tableRuleBiz.getMinBetAmount());
        bizBO.setMaxBetAmount(tableRuleBiz.getMaxBetAmount());
        bizBO.setMinFollowAmount(tableRuleBiz.getMinFollowAmount());

        tableRuleDO.setBizValue(JacksonUtils.toJsonString(bizBO));
        return tableRuleDO;
    }

    @Override
    public HoldemTableRuleResVO buildTableRuleRes(TableDO tableDO) {
        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(tableDO.getTableRuleId());
        HoldemTableRuleResVO result = new HoldemTableRuleResVO();
        BeanUtils.copyProperties(result, tableRuleDO);
        HoldemTableRuleBO ruleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
        result.setBigBlindAmount(ruleBO.getBigBlindAmount());
        result.setSmallBlindAmount(ruleBO.getSmallBlindAmount());
        result.setAnte(ruleBO.getAnte());
        result.setMinBetAmount(ruleBO.getMinBetAmount());
        result.setMaxBetAmount(ruleBO.getMaxBetAmount());
        ruleBO.setMinFollowAmount(ruleBO.getMinFollowAmount());
        return result;
    }
}
