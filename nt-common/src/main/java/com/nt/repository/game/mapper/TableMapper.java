package com.nt.repository.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.model.bo.game.GroupQueueKeyResBO;
import com.nt.model.bo.game.GroupQueueKeySumPlayerResBO;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TableMapper extends BaseMapper<TableDO> {

    void subCurrentPlayerNum(@Param("id") Long id, @Param("num") Integer num);

    void addCurrentPlayerNum(@Param("id") Long id, @Param("num") Integer num);

    List<GroupQueueKeySumPlayerResBO> countPlayersByQueueKeys(@Param("queueKeys") List<String> queueKeys);

    List<GroupQueueKeyResBO> getOneIdGroupByQueueKey(@Param("adminUserId") Long adminUserId,
                                                     @Param("roomType") Integer roomType,
                                                     @Param("walletType") Integer walletType,
                                                     @Param("gameScale") Integer gameScale);
}
