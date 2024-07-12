package com.nt.facade;

import com.google.common.collect.Lists;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.req.game.holdem.HoldemStatReqVO;
import com.nt.model.res.Holdem.HoldemStatListResVO;
import com.nt.model.res.Holdem.HoldemStatPreviewResVO;
import com.nt.model.res.Holdem.HoldemStatResVO;
import com.nt.repository.game.HoldemPlayerStatRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.domain.holdem.HoldemPlayerStatDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Component
@Slf4j
public class StatFacade {

    @Resource
    private HoldemPlayerStatRepository holdemPlayerStatRepository;

    @Resource
    private TableRepository tableRepository;

    @Resource
    private TableRuleRepository tableRuleRepository;

    public HoldemStatResVO stat4Holdem(AppUserDO userLogin, HoldemStatReqVO reqVO) {

        LocalDate minStatDay = LocalDate.now().minusDays(30); //查询30天的数据

        List<HoldemPlayerStatDO> statList = holdemPlayerStatRepository.listByUserId(userLogin.getId(),
                reqVO.getWalletType(), minStatDay);

        HoldemStatResVO resVO = new HoldemStatResVO();

        if (CollectionUtils.isEmpty(statList)) {
            return resVO;
        }
        HoldemStatPreviewResVO previewResVO = resVO.getPreviewResVO();
        previewResVO.setTotalBuyIn(statList.size());

        BigDecimal totalBuyIn = BigDecimal.ZERO;
        BigDecimal totalWin = BigDecimal.ZERO;

        List<HoldemStatListResVO> listResVOS = resVO.getListResVOS();

        List<TableDO> tableDOList = tableRepository.listByIds(statList.stream().map(HoldemPlayerStatDO::getTableId).collect(Collectors.toSet()));
        Map<Long, TableDO> tableDOMap = CollectionUtils.isEmpty(tableDOList) ? new HashMap<>()
                : tableDOList.stream().collect(Collectors.toMap(TableDO::getId, tb -> tb));

        Map<Long, TableRuleDO> ruleDOMap = tableRuleRepository.mapByIds(Lists.transform(tableDOList, TableDO::getTableRuleId));

        for (HoldemPlayerStatDO statDO : statList) {
            previewResVO.setBigBlandTimes(previewResVO.getBigBlandTimes() + statDO.getBigBlandTimes());
            previewResVO.setSmallBlandTimes(previewResVO.getSmallBlandTimes() + statDO.getSmallBlandTimes());
            previewResVO.setTotalGame(previewResVO.getTotalGame() + statDO.getTotalGameNum());
            previewResVO.setWinGame(previewResVO.getWinGame() + statDO.getWinGameNum());
            previewResVO.setRaiseNum(previewResVO.getRaiseNum() + statDO.getRaiseNum());
            previewResVO.setAllInNum(previewResVO.getAllInNum() + statDO.getAllInNum());
            totalBuyIn = totalBuyIn.add(statDO.getBuyInAmount());
            totalWin = totalWin.add(statDO.getBuyOutAmount()).subtract(statDO.getBuyInAmount());

            HoldemStatListResVO listResVO = new HoldemStatListResVO();

            listResVO.setRoomName("holdem");
            listResVO.setWalletType(statDO.getWalletType());
            listResVO.setWinAmount(statDO.getBuyOutAmount().subtract(statDO.getBuyInAmount()));

            TableDO tableDO = tableDOMap.get(statDO.getTableId());
            if (null != tableDO) {
                listResVO.setTableNo(tableDO.getTableNo());
                listResVO.setRoomType(tableDO.getRoomType());
                listResVO.setTotalPlayerNum(tableDO.getTablePlayerNumLimit());

                HoldemTableBO tableBO = JacksonUtils.parseObject(tableDO.getBizValue(), HoldemTableBO.class);
                listResVO.setTableType(tableBO.getTableType());

                TableRuleDO ruleDO = ruleDOMap.get(tableDO.getTableRuleId());
                if (null != ruleDO) {
                    HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(ruleDO.getBizValue(), HoldemTableRuleBO.class);
                    listResVO.setSmallBlindAmount(tableRuleBO.getSmallBlindAmount());
                    listResVO.setBigBlindAmount(tableRuleBO.getBigBlindAmount());
                    listResVO.setAnte(tableRuleBO.getAnte());
                    listResVO.setGameScale(ruleDO.getTableScale());
                }
            }
            listResVOS.add(listResVO);
        }
        previewResVO.setTotalWin(totalWin);
        previewResVO.setAvgBuyIn(totalBuyIn.divide(BigDecimal.valueOf(statList.size()), 4, RoundingMode.DOWN));
        previewResVO.setAvgWin(totalWin.divide(BigDecimal.valueOf(statList.size()), 4, RoundingMode.DOWN));
        previewResVO.setWinRate(BigDecimal.valueOf(previewResVO.getWinGame()).divide(BigDecimal.valueOf(previewResVO.getTotalGame()), 2, RoundingMode.UP));
        return resVO;
    }
}
