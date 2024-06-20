package com.nt.job.game;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerActionStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.helper.TableHelper;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.TableDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 玩家桌上的动作所引起的变化，如进桌、坐下、离开
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class HoldemTableJob {
    @Resource
    private PlayerActionRepository playerActionRepository;
    @Resource
    private TableHelper tableHelper;
    @Resource
    private TableRepository tableRepository;
//
//    /**
//     * 每1秒执行一次，轮询PlayerAction中tableAction不为空的动作
//     * 1. playerAction表中tableAction不为空
//     * 2. 未通知之前的状态
//     * @see com.nt.common.enums.game.PlayerActionStatus
//     */
//    @Scheduled(cron = "0/1 * * * * ?")
//    @Async("gameJobPool")
//    public void doTableNotifyJob() {
//        List<PlayerActionDO> unNotifiedAction = playerActionRepository.listByStatusListAndRoomType(
//                Lists.newArrayList(PlayerActionStatus.NEW.getCode())
//                ,RoomType.HOLDEM.getCode());
//        if (CollectionUtils.isEmpty(unNotifiedAction)) {
//            return;
//        }
//
//        // 按桌筛选
//        Set<Long> tableIdSet = unNotifiedAction.stream().map(PlayerActionDO::getTableId).collect(Collectors.toSet());
//        for (Long tableId : tableIdSet) {
//            tableHelper.notifyTableAll(tableId);
//        }
//
//        // 更新为已通知状态
//        List<PlayerActionDO> updateList = Lists.newArrayList();
//        for (PlayerActionDO playerActionDO : unNotifiedAction) {
//            PlayerActionDO updateDO = new PlayerActionDO();
//            updateDO.setId(playerActionDO.getId());
//            updateDO.setStatus(PlayerActionStatus.NOTIFIED.getCode());
//            updateList.add(updateDO);
//        }
//        playerActionRepository.updateBatchById(updateList);
//    }

    /**
     * 1. 找出所有有动作的桌 (除观看)
     * 2. 动作阶段为已处理之前
     * 3. 尝试开始一场游戏
     */
//    @Scheduled(cron = "0/1 * * * * ?")
//    @Async("gameJobPool")
//    public void startOneGame() {
//        List<PlayerActionDO> unNotifiedAction = playerActionRepository.listByStatusListAndRoomType(
//                Lists.newArrayList(PlayerActionStatus.NEW.getCode(), PlayerActionStatus.NOTIFIED.getCode())
//                ,RoomType.HOLDEM.getCode());
//        if (CollectionUtils.isEmpty(unNotifiedAction)) {
//            return;
//        }
//
//        // 按桌筛选
//        Set<Long> tableIdSet = unNotifiedAction.stream().map(PlayerActionDO::getTableId).collect(Collectors.toSet());
//        List<TableDO> tableDOS = tableRepository.listByIds(Lists.newArrayList(tableIdSet));
//
//        for (TableDO tableDO : tableDOS) {
//            tableHelper.startGame(tableDO);
//        }
//    }
}
