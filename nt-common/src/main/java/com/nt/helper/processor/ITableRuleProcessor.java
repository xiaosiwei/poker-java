package com.nt.helper.processor;

import com.nt.model.req.game.TableRuleReqVO;
import com.nt.repository.game.domain.TableRuleDO;

public interface ITableRuleProcessor {
    TableRuleDO initBizValue(TableRuleDO tableRuleDO, TableRuleReqVO tableRuleReqVO);
}
