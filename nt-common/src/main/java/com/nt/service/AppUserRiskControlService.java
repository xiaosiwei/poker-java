package com.nt.service;

import com.nt.repository.game.domain.PlayerDO;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/7/4
 **/
public interface AppUserRiskControlService {


    /**
     * 判断用户在该桌子上是否可能作弊
     *
     * @param ip   IP地址
     * @param lat  精度
     * @param lon  纬度
     * @param existPlayerIds 需要判断的玩家列表
     * @return 是否存在作弊风险
     */
    boolean possibleCheating(String ip, double lat, double lon, List<Long> existPlayerIds);

    void saveUserExt(PlayerDO playerDO, String ip, double lat, double lon);

}
