package com.nt.repository.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.user.domain.AppUserDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppUserMapper extends BaseMapper<AppUserDO> {
    List<Long> listIdByType(@Param("userType") Integer userType, @Param("offset") int offset, @Param("limit") int limit);

    List<String> existAddr(@Param("publicAddressList") List<String> publicAddressList);

}
