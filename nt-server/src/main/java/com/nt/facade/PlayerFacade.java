package com.nt.facade;


import com.google.common.collect.Lists;
import com.nt.model.res.PlayerInfoVO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlayerFacade {
    @Resource
    private PlayerRepository playerRepository;
    public List<PlayerInfoVO> getPlayerSocialInfos(List<Long> playerIds) {
        if (CollectionUtils.isEmpty(playerIds)) {
            return Lists.newArrayList();
        }

        List<PlayerDO> playerDOS = playerRepository.listByIds(playerIds);
        if (CollectionUtils.isEmpty(playerDOS)) {
            return Lists.newArrayList();
        }

        return playerDOS.stream().map(o -> {
            PlayerInfoVO vo = new PlayerInfoVO();
            vo.setId(o.getId());
            vo.setUserId(o.getUserId());
            vo.setSex(o.getSex());
            vo.setAvatar(o.getAvatar());
            vo.setName(o.getName());
            return vo;
        }).collect(Collectors.toList());
    }
}
