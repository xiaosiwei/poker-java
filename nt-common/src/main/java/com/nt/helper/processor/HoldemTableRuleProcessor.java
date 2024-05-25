package com.nt.helper.processor;

import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.game.holdem.HoldemTableRuleBizBO;
import com.nt.model.req.game.holdem.HoldemTableRuleBizReqVO;
import com.nt.model.req.game.TableRuleReqVO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import org.springframework.stereotype.Component;

@Component
public class HoldemTableRuleProcessor implements ITableRuleProcessor {

    @Override
    public TableRuleDO initBizValue(TableRuleDO tableRuleDO, TableRuleReqVO tableRuleReqVO) {
        AssertUtils.isTrue(tableRuleReqVO.getTablePlayerNumLimit() > 1 && tableRuleReqVO.getTablePlayerNumLimit() < 9,
                IResponseStatusMsg.APIEnum.GAME_RULE_INVALID);

        HoldemTableRuleBizReqVO tableRuleBiz = tableRuleReqVO.getHoldemTableRule();
        AssertUtils.notNull(tableRuleBiz, IResponseStatusMsg.APIEnum.GAME_RULE_INVALID);

        HoldemTableRuleBizBO bizBO = new HoldemTableRuleBizBO();
        bizBO.setAnte(tableRuleBiz.getAnte());
        bizBO.setSmallBlindAmount(tableRuleBiz.getSmallBlindAmount());
        bizBO.setBigBlindAmount(tableRuleBiz.getBigBlindAmount());
        bizBO.setMinBetAmount(tableRuleBiz.getMinBetAmount());
        bizBO.setMaxBetAmount(tableRuleBiz.getMaxBetAmount());
        bizBO.setMinFollowAmount(tableRuleBiz.getMinFollowAmount());

        tableRuleDO.setBizValue(JacksonUtils.toJsonString(bizBO));
        return tableRuleDO;
    }
}
