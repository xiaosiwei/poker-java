package com.nt.helper.processor;

import com.nt.model.req.game.TableRuleReqVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;

public interface ITableRuleProcessor {
    TableRuleDO initBizValue(TableRuleDO tableRuleDO, TableRuleReqVO tableRuleReqVO);

    HoldemTableRuleResVO buildTableRuleRes(TableDO tableDO);
}
