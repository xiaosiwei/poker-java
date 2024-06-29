package com.nt.repository.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;


@Repository
public interface GamePlayerRelationMapper extends BaseMapper<GamePlayerRelationDO> {
    @Select("<script>" +
            "SELECT game_id, COUNT(*) AS count " +
            "FROM nt_game_player_relation " +
            "WHERE game_id IN " +
            "<foreach item='item' index='index' collection='gameIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach> " +
            "GROUP BY game_id" +
            "</script>")
    List<Map<String, Object>> countByIds(@Param("gameIds") List<Long> gameIds);
}
