package com.nt.facade;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.RoomType;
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
import com.nt.utils.TableUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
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

    public List<HoldemTableListResVO> tableList(AppUserDO userDO, TableListReqVO reqVO) {

        List<TableDO> tableDOList = tableRepository.list4Home(userDO.getAdminUserId(), reqVO);
        if (CollectionUtils.isEmpty(tableDOList)) {
            return new ArrayList<>();
        }

        if (null != reqVO.getTableType()) {
            tableDOList = tableDOList.stream().filter(rule -> {
                HoldemTableBO tableBO = JacksonUtils.parseObject(rule.getBizValue(), HoldemTableBO.class);
                return tableBO.getTableType().equals(reqVO.getTableType());
            }).collect(Collectors.toList());
        }

        List<TableRuleDO> ruleDOList = tableRuleRepository.listByIds(tableDOList.stream().map(TableDO::getTableRuleId).collect(Collectors.toList()));
        if (null != reqVO.getGameScale()) {
            ruleDOList = ruleDOList.stream().filter(rule -> reqVO.getGameScale().equals(rule.getTableScale()))
                    .collect(Collectors.toList());
        }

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
