package com.nt.service.impl;

import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.user.RiskPlayerInfoRepository;
import com.nt.repository.user.domain.RiskPlayerInfoDO;
import com.nt.service.RiskControlService;
import com.nt.utils.DistanceCalculator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
@Slf4j
@Service
public class RiskControlServiceImpl implements RiskControlService {

    /**
     * 同一桌子玩家间的最小距离
     */
    private static final Double MIN_DISTANCE = 1000d;

    @Resource
    private RiskPlayerInfoRepository riskPlayerInfoRepository;

    @Value("${plat.risk.control.switch:false}")
    private boolean open;

    @Override
    public boolean possibleCheating(String ip, double lat, double lon, List<Long> existPlayerIds) {

        if (!open) {
            log.warn("当前风险控制已经关闭，ip={}, lat={}, lon={}", ip, lat, lon);
            return false;
        }

        if (CollectionUtils.isEmpty(existPlayerIds)) {
            return false;
        }

        List<RiskPlayerInfoDO> extDOList = riskPlayerInfoRepository.listByPlayerIds(existPlayerIds);

        List<RiskPlayerInfoDO> sameIpList = extDOList.stream().filter(extDO -> extDO.getIp().equals(ip)).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(sameIpList)) {
            log.warn("当前桌子存在相同IP的用户尝试加入桌子，ip={}, playerId={}", ip, sameIpList.stream().map(RiskPlayerInfoDO::getPlayerId).collect(Collectors.toList()));
            return true;
        }

        List<Long> samePositionList = new ArrayList<>();
        for (RiskPlayerInfoDO riskPlayerInfoDO : extDOList) {
            double distance = DistanceCalculator.calculateDistance(lat, lon, riskPlayerInfoDO.getLat(), riskPlayerInfoDO.getLon());
            if (MIN_DISTANCE.compareTo(distance) >= 0) {
                samePositionList.add(riskPlayerInfoDO.getPlayerId());
                log.warn("当前桌子存在距离较近的用户尝试加入桌子，lat1={}, lon1={}, lat2={}, lon2={}, playerId={}",
                        lat, lon, riskPlayerInfoDO.getLat(), riskPlayerInfoDO.getLon(), riskPlayerInfoDO.getPlayerId());
            }
        }

        return CollectionUtils.isNotEmpty(samePositionList);
    }

    @Override
    public void saveUserExt(PlayerDO playerDO, String ip, double lat, double lon) {
        RiskPlayerInfoDO extDO = riskPlayerInfoRepository.getByPlayerId(playerDO.getId());
        if (null == extDO) {
            extDO = new RiskPlayerInfoDO();
            extDO.setUserId(playerDO.getUserId());
            extDO.setIp(ip);
            extDO.setLon(lon);
            extDO.setLat(lat);
            extDO.setDevice("");
            extDO.setPlayerId(playerDO.getId());
            extDO.setAdminUserId(playerDO.getAdminUserId());
            extDO.setLastLoginTime(LocalDateTime.now());
            riskPlayerInfoRepository.save(extDO);
        } else {
            extDO.setIp(ip);
            extDO.setLon(lon);
            extDO.setLat(lat);
            extDO.setLastLoginTime(LocalDateTime.now());
            riskPlayerInfoRepository.updateById(extDO);
        }
    }
}
