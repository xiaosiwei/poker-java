package com.nt.model.bo.game;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/7/5
 **/
@Data
public class HoldemActionHandlerBO extends ActionHandlerBO {

    //需要从 tableDO 里面序列化出来
    private HoldemTableBO tableBO;

    //需要从 tableRuleDO 里面序列化出来
    private HoldemTableRuleBO tableRuleBO;

    //需要从 gameDO 里面序列化出来
    private HoldemGameBO gameBO;

    //需要从 playerList 里面筛选出来
    private PlayerDO playerDO;

    //需要从 relationList 里面筛选出来
    private GamePlayerRelationDO relationDO;

    //需要从 relationBO 里面序列化出来
    private HoldemGamePlayerBO playerBO;

    //运行时产生的数据，无需进行存储
    private HoldemActionRuntimeBO runningData;

    public void clearBiz() {
//        this.tableBO = null;
        this.tableRuleBO = null;
        this.gameBO = null;
        this.playerDO = null;
        this.relationDO = null;
        this.playerBO = null;
        this.runningData = null;
    }


    public List<GamePlayerRelationDO> activityRelationList() {
        return this.getRelationList().stream()
                .filter(relationDO -> !BizPlayerStatus.isFinalByCode(relationDO.getBizPlayerStatus()))
                .collect(Collectors.toList());
    }

    public void initCurPlayData(Long playerId) {
        this.playerDO = this.getPlayerList().stream().filter(play -> play.getId().equals(playerId))
                .findFirst().orElse(null);
        this.relationDO = this.getRelationList().stream().filter(rela -> rela.getPlayerId().equals(playerId))
                .findFirst().orElse(null);
        if (null != relationDO) {
            this.playerBO = JSON.parseObject(this.relationDO.getBizValue(), HoldemGamePlayerBO.class);
        }
    }

}
