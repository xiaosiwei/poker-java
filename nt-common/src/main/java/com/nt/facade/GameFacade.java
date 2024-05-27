package com.nt.facade;

import com.nt.repository.game.domain.GameDO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameFacade {

    @Transactional(rollbackFor = Throwable.class)
    public void finished(GameDO gameDO) {

        // TODO: 2024/5/27 待实现
        //1.更新游戏状态为已抽水
        //2.统计所有注额
        //3.计算分红
        //4.实际胜者收入
        //5.

    }

}
