package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.TableType;
import com.nt.model.bo.game.GroupQueueKeyResBO;
import com.nt.model.bo.game.GroupQueueKeySumPlayerResBO;
import com.nt.model.query.TableQueryParam;
import com.nt.model.req.game.QuickJoinParamVO;
import com.nt.model.req.game.TableListReqVO;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.mapper.TableMapper;
import com.nt.repository.game.mapper.TableRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class TableRepositoryImpl extends ServiceImpl<TableMapper, TableDO> implements TableRepository {

    @Override
    public TableDO getByPassword(String password) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableDO::getPassword, password);
        return getOne(wrapper);
    }

    @Override
    public TableDO getOneByTableNo(Long adminUserId, Integer roomTypem, Integer tableNo) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableDO::getAdminUserId, adminUserId);
        wrapper.eq(TableDO::getRoomType, roomTypem);
        wrapper.eq(TableDO::getTableNo, tableNo);
        return getOne(wrapper);
    }

    @Override
    public List<TableDO> list4Home(Long adminUserId, TableListReqVO reqVO) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableDO::getRoomType, reqVO.getRoomType());
        wrapper.eq(TableDO::getAdminUserId, adminUserId);
        wrapper.ne(TableDO::getTableType, TableType.TURBO_DOLLAR.getCode()); //基础查询不查询快速场桌子
        if (null != reqVO.getWalletType()) {
            wrapper.eq(TableDO::getWalletType, reqVO.getWalletType());
        }

        if (null != reqVO.getTableType()) {
            wrapper.eq(TableDO::getTableType, reqVO.getTableType());
        }

        if (null != reqVO.getGameScale()) {
            wrapper.eq(TableDO::getTableScale, reqVO.getGameScale());
        }

        wrapper.ne(TableDO::getStatus, TableStatus.CLOSE.getCode()); //非关闭状态下的桌子
        wrapper.eq(TableDO::getIsSelfDefinition, 0); //只能查询非自定义的桌子
        return list(wrapper);
    }

    @Override
    public List<TableDO> listByParam(TableQueryParam queryParam) {
        LambdaQueryWrapper<TableDO> wrapper = buildWrapperByParam(queryParam);
        return list(wrapper);
    }

    @Override
    public List<TableDO> listFast4First(Long adminUserId, TableListReqVO reqVO) {
        List<GroupQueueKeyResBO> resList = baseMapper.getOneIdGroupByQueueKey(adminUserId, reqVO.getRoomType(), reqVO.getWalletType(), reqVO.getGameScale());
        if (CollectionUtils.isEmpty(resList)) {
            return new ArrayList<>();
        }
        return listByIds(resList.stream().map(GroupQueueKeyResBO::getTableId).collect(Collectors.toList()));
    }

    @Override
    public List<GroupQueueKeySumPlayerResBO> countPlayersByQueueKeys(List<String> queueKeys) {
        return baseMapper.countPlayersByQueueKeys(queueKeys);
    }

    @Override
    public Map<Long, TableDO> mapByIds(List<Long> ids) {
        List<TableDO> tableDOS = listByIds(ids);
        return tableDOS.stream().collect(Collectors.toMap(TableDO::getId, Function.identity()));
    }

    @Override
    public TableDO getOneQuickTable(QuickJoinParamVO paramVO) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableDO::getTableType, paramVO.getTableType());
        wrapper.eq(TableDO::getTableScale, paramVO.getTableScale());
        wrapper.eq(TableDO::getWalletType, paramVO.getWalletType());
        wrapper.eq(TableDO::getTablePlayerNumLimit, paramVO.getPlayerNumLimit());
        wrapper.eq(TableDO::getStatus, TableStatus.OPEN.getCode());
        wrapper.orderByDesc(TableDO::getCurPlayerNum);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public void addCurrentPlayerNum(Long id, Integer num) {
        baseMapper.addCurrentPlayerNum(id, num);
    }

    @Override
    public void subCurrentPlayerNum(Long id, Integer num) {
        baseMapper.subCurrentPlayerNum(id, num);
    }

    @Override
    public List<TableDO> listAllHasUserTables(Integer tableStatus) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(TableDO::getCurPlayerNum, 0);
        wrapper.eq(TableDO::getStatus, tableStatus);
        return list(wrapper);
    }

    private LambdaQueryWrapper<TableDO> buildWrapperByParam(TableQueryParam param) {
        LambdaQueryWrapper<TableDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(param.getId()), TableDO::getId, param.getId());
        wrapper.eq(Objects.nonNull(param.getTableNo()), TableDO::getTableNo, param.getTableNo());
        wrapper.eq(Objects.nonNull(param.getAdminUserId()), TableDO::getAdminUserId, param.getAdminUserId());
        wrapper.eq(Objects.nonNull(param.getStatus()), TableDO::getStatus, param.getStatus());
        wrapper.eq(Objects.nonNull(param.getWalletType()), TableDO::getWalletType, param.getWalletType());
        return wrapper;
    }
}
