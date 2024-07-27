package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.bo.game.GroupQueueKeySumPlayerResBO;
import com.nt.model.query.TableQueryParam;
import com.nt.model.req.game.QuickJoinParamVO;
import com.nt.model.req.game.TableListReqVO;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableDO;

import java.util.List;
import java.util.Map;

public interface TableRepository extends IService<TableDO> {
    TableDO getByPassword(String password);

    TableDO getOneByTableNo(Long adminUserId, Integer roomType, Integer tableNo);

    List<TableDO> list4Home(Long adminUserId, TableListReqVO reqVO);

    List<TableDO> listByParam(TableQueryParam queryParam);

    List<TableDO> listFast4First(Long adminUserId, TableListReqVO reqVO);

    List<GroupQueueKeySumPlayerResBO> countPlayersByQueueKeys(List<String> queueKeys);

    Map<Long, TableDO> mapByIds(List<Long> ids);

    TableDO getOneQuickTable(QuickJoinParamVO paramVO);

    void addCurrentPlayerNum(Long id, Integer num);
    void subCurrentPlayerNum(Long id, Integer num);

    List<TableDO> listAllHasUserTables(Integer tableStatus);
}
