package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.RoomRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.mapper.RoomMapper;
import com.nt.repository.game.mapper.TableRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class RoomRepositoryImpl extends ServiceImpl<RoomMapper, RoomDO> implements RoomRepository {

}
