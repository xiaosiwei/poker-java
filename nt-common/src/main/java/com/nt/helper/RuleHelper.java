package com.nt.helper;

import com.nt.common.enums.game.RoomType;
import com.nt.helper.processor.HoldemTableRuleProcessor;
import com.nt.helper.processor.ITableRuleProcessor;
import com.nt.model.req.game.TableRuleReqVO;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Component
public class RuleHelper {
    private final Map<RoomType, ITableRuleProcessor> ruleProcessorMap = new HashMap<>();
    @Resource
    private HoldemTableRuleProcessor holdemTableRuleProcessor;
    @Resource
    private TableRuleRepository tableRuleRepository;

    @PostConstruct
    public void initRuleProcessorMap() {
        ruleProcessorMap.put(RoomType.HOLDEM, holdemTableRuleProcessor);
    }

    public TableRuleDO createTableRule(TableRuleReqVO tableRuleReqVO, TableDO tableDO) {
        // 通用字段
        TableRuleDO tableRuleDO = new TableRuleDO();
        tableRuleDO.setAdminUserId(tableRuleDO.getAdminUserId());
        tableRuleDO.setTableId(tableDO.getId());
        tableRuleDO.setTableScale(tableRuleDO.getTableScale());
        tableRuleDO.setRoomType(tableRuleDO.getRoomType());
        tableRuleDO.setTablePlayerNumLimit(tableRuleReqVO.getTablePlayerNumLimit());
        tableRuleDO.setMinBuyInAmount(tableRuleReqVO.getMinBuyInAmount());
        tableRuleDO.setMaxBuyInAmount(tableRuleReqVO.getMaxBuyInAmount());

        ITableRuleProcessor ruleProcessor = ruleProcessorMap.get(RoomType.byCode(tableDO.getRoomType()));
        tableRuleDO = ruleProcessor.initBizValue(tableRuleDO, tableRuleReqVO);
        tableRuleRepository.save(tableRuleDO);

        return tableRuleDO;
    }
}
