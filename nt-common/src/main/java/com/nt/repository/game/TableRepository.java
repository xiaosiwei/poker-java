package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableDO;

public interface TableRepository extends IService<TableDO> {
    TableDO getByPassword(String password);

    TableDO getOneByTableNo(int tableNo);
}
