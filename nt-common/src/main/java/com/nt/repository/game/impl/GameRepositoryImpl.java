package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.RoomRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.mapper.GameMapper;
import com.nt.repository.game.mapper.RoomMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class GameRepositoryImpl extends ServiceImpl<GameMapper, GameDO> implements GameRepository {

}
