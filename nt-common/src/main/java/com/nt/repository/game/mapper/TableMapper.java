package com.nt.repository.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface TableMapper extends BaseMapper<TableDO> {

    void subCurrentPlayerNum(@Param("id") Long id, @Param("num") Integer num);

    void addCurrentPlayerNum(@Param("id") Long id, @Param("num") Integer num);
}
