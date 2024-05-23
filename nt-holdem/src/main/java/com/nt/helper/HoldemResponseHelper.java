package com.nt.helper;

import com.google.common.collect.Lists;
import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.JacksonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.Arrays;
import java.util.List;

public class HoldemResponseHelper {
    /**
     * 主要是为了构造持卡信息
     * @param playerDO
     * @param currentUserId
     * @return
     */
    public static HoldemPlayerResVO buildPlayerResponse(PlayerDO playerDO, Long currentUserId) {
        HoldemPlayerResVO result = new HoldemPlayerResVO();
        BeanUtils.copyProperties(playerDO, result);

        if (StringUtils.isNotBlank(playerDO.getHoldCards())) {
            List<HoldemCardBO> cardBOS = Arrays.asList(JacksonUtils.parseArray(playerDO.getHoldCards(), HoldemCardBO.class));
            result.setHoldCardNum(cardBOS.size());
            if (playerDO.getUserId().equals(currentUserId)) {
                result.setHoldCards(cardBOS);
            }
        }

        return result;
    }

    public static List<HoldemPlayerResVO> buildPlayerResponseList(List<PlayerDO> playerDOS, Long currentUserId) {
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        if (CollectionUtils.isEmpty(playerDOS)) {
            return result;
        }

        for (PlayerDO playerDO : playerDOS) {
            result.add(buildPlayerResponse(playerDO, currentUserId));
        }

        return result;
    }
}
