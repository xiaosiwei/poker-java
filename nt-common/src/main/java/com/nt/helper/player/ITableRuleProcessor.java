package com.nt.helper.player;

import com.nt.model.req.holdem.TableRuleReqVO;
import com.nt.repository.game.domain.TableRuleDO;

public interface ITableRuleProcessor {
    TableRuleDO initBizValue(TableRuleDO tableRuleDO, TableRuleReqVO tableRuleReqVO);
}
