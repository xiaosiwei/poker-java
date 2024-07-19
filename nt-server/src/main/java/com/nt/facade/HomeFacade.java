package com.nt.facade;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.model.bo.game.GroupQueueKeySumPlayerResBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.req.game.TableListReqVO;
import com.nt.model.res.GameInfoVO;
import com.nt.model.res.Holdem.HoldemTableListResVO;
import com.nt.model.res.HomeResVO;
import com.nt.repository.admin.AppNoticeRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserService;
import com.nt.utils.JacksonUtils;
import com.nt.utils.TableQueueUtils;
import com.nt.utils.TableUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Component
@Slf4j
public class HomeFacade {

    @Resource
    private AppNoticeRepository appNoticeRepository;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private AppUserService userService;
    @Resource
    private PlayerRepository playerRepository;


    public HomeResVO basic() {
        HomeResVO resVO = new HomeResVO();
        resVO.setNoticeList(appNoticeRepository.listShowHomeList());
        List<GameInfoVO> roomList = new ArrayList<>();
        for (RoomType value : RoomType.values()) {
            GameInfoVO gameInfoVO = new GameInfoVO();
            gameInfoVO.setRoomType(value.getCode());
            gameInfoVO.setName(value.getMessage());
            roomList.add(gameInfoVO);
        }
        resVO.setRoomList(roomList);
        return resVO;
    }

    public List<HoldemTableListResVO> listFastTableList(AppUserDO userDO, TableListReqVO reqVO) {

        List<TableDO> tableDOList = tableRepository.listFast4First(userDO.getAdminUserId(), reqVO);
        if (CollectionUtils.isEmpty(tableDOList)) {
            return new ArrayList<>();
        }
        Map<String, TableDO> groupMap = tableDOList.stream()
                .collect(Collectors.toMap(TableDO::getQueueKey, tab -> tab, (a, b) -> a));

        List<GroupQueueKeySumPlayerResBO> playerCount = tableRepository.countPlayersByQueueKeys(new ArrayList<>(groupMap.keySet()));
        Map<String, Long> playerCountMap = CollectionUtils.isEmpty(playerCount) ? new HashMap<>()
                : playerCount.stream().collect(Collectors.toMap(GroupQueueKeySumPlayerResBO::getQueueKey, GroupQueueKeySumPlayerResBO::getPlayerCount));
        List<TableRuleDO> ruleDOList = tableRuleRepository.listByIds(groupMap.values().stream().map(TableDO::getTableRuleId).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(ruleDOList)) {
            return new ArrayList<>();
        }
        Map<Long, TableRuleDO> tableRuleDOMap = ruleDOList.stream().collect(Collectors.toMap(TableRuleDO::getId, Function.identity()));

        List<HoldemTableListResVO> resList = new ArrayList<>();
        for (TableDO tableDO : tableDOList) {
            TableRuleDO tableRuleDO = tableRuleDOMap.get(tableDO.getTableRuleId());
            if (null == tableRuleDO) {
                continue;
            }
            HoldemTableListResVO resVO = new HoldemTableListResVO();
            BeanUtils.copyProperties(tableDO, resVO);
            resVO.setRuleResVO(TableUtils.buildTableRuleRes(tableRuleDO));
            Long curPlayerNum = playerCountMap.get(tableDO.getQueueKey());
            resVO.setCurPlayerNum(null == curPlayerNum ? 0 : curPlayerNum.intValue());
            resList.add(resVO);
        }
        //根据人数倒序
        resList.sort(Comparator.comparing(HoldemTableListResVO::getCurPlayerNum).reversed());
        return resList;
    }

    public List<HoldemTableListResVO> tableList(AppUserDO userDO, TableListReqVO reqVO) {

        List<TableDO> tableDOList = tableRepository.list4Home(userDO.getAdminUserId(), reqVO);
        if (CollectionUtils.isEmpty(tableDOList)) {
            return new ArrayList<>();
        }

        List<TableRuleDO> ruleDOList = tableRuleRepository.listByIds(tableDOList.stream().map(TableDO::getTableRuleId).collect(Collectors.toList()));

        if (CollectionUtils.isEmpty(ruleDOList)) {
            return new ArrayList<>();
        }

        List<Long> ownerUserIds = tableDOList.stream().map(TableDO::getOwnerUserId).collect(Collectors.toList());

        Map<Long, AppUserDO> userMap = userService.mapByIds(ownerUserIds);

        //根据权重倒序排列
        ruleDOList.sort(Comparator.comparing(TableRuleDO::getWeight).reversed());

        // 获得桌子人数
        Map<Long, List<PlayerDO>> tablePlayerNumMap = playerRepository.mapByTableIdsAndStatus(
                Lists.transform(tableDOList, TableDO::getId), PlayerStatus.statusCodeOnTable());

        List<HoldemTableListResVO> resList = new ArrayList<>();

        List<HoldemTableListResVO> fastList = this.listFastTableList(userDO, reqVO);
        if (CollectionUtils.isNotEmpty(fastList)) {
            resList.addAll(fastList); //添加返回快速场数据
        }
        Map<Long, TableRuleDO> tableRuleDOMap = ruleDOList.stream().collect(Collectors.toMap(TableRuleDO::getId, Function.identity()));
        for (TableDO tableDO : tableDOList) {
            TableRuleDO tableRuleDO = tableRuleDOMap.get(tableDO.getTableRuleId());
            if (null == tableRuleDO) {
                continue;
            }
            HoldemTableListResVO resVO = new HoldemTableListResVO();
            BeanUtils.copyProperties(tableDO, resVO);
            resVO.setRuleResVO(TableUtils.buildTableRuleRes(tableRuleDO));

            // 头像，人数 (如果没有owner，就按第一个)
            AppUserDO owner = userMap.get(tableDO.getOwnerUserId());
            List<PlayerDO> playerDOS = tablePlayerNumMap.getOrDefault(tableDO.getId(), Lists.newArrayList());
            if (null != owner) {
                resVO.setOwnerAvatar(owner.getAvatar());
                resVO.setOwnerName(owner.getName());
            } else {
                if (CollectionUtils.isNotEmpty(playerDOS)) {
                    PlayerDO playerDO = playerDOS.get(0);
                    resVO.setOwnerAvatar(playerDO.getAvatar());
                    resVO.setOwnerName(playerDO.getName());
                }
            }
            resVO.setCurPlayerNum(playerDOS.size());

            resList.add(resVO);
        }

        return resList;
    }
}
