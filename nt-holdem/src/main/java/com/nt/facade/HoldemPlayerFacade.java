package com.nt.facade;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Service
public class HoldemPlayerFacade {
    @Resource
    private GameRepository gameRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;

    @Transactional(rollbackFor = Throwable.class)
    public Boolean playerAction(Long userId, PlayerActionReqVO request) {
        AssertUtils.notNull(request.getGameId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        GameDO gameDO = gameRepository.getById(request.getGameId());
        PlayerDO playerDO = playerRepository.getOneByUserIdAndGameId(userId, gameDO.getId());
        HoldemPlayerAction playerAction = HoldemPlayerAction.byCode(request.getPlayerAction());

        switch (playerAction) {
            case CHECK:
                holdemPlayerProcessor.check(playerDO.getId());
                break;
            case FOLD:
                holdemPlayerProcessor.fold(playerDO.getId());
                break;
            case CALL:
            case RAISE:
            case ALL_IN:
                holdemPlayerProcessor.bet(playerDO.getId(), request.getAmount(), playerAction);
        }
        return true;
    }
}
