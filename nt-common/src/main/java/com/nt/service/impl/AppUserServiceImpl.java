package com.nt.service.impl;

import com.nt.common.enums.SexType;
import com.nt.common.enums.UserStatusEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserService;
import com.nt.utils.PasswordEncryptor;
import com.nt.utils.RandomCodeUtils;
import com.nt.utils.ReferUserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AppUserServiceImpl implements AppUserService {
    @Resource
    private AppUserRepository userRepository;


    @Override
    public AppUserDO getById(Long userId) {
        return userRepository.getById(userId);
    }

    @Override
    public AppUserDO createUser(Long adminUserId, Long referUserId, Long telegramUserId, String name) {
        AppUserDO userDO = new AppUserDO();

        AppUserDO referUserDO = userRepository.getById(referUserId);

        if (null == referUserDO) {
            throw new IllegalArgumentException("invalid referUserId!!!!!");
        }

        userDO.setReferUserId(referUserId);
        userDO.setReferChain(ReferUserUtils.buildReferChain(referUserDO));
        userDO.setTelegramUserId(telegramUserId);
        userDO.setUserType(UserTypeEnum.NORMAL.code());
        userDO.setReferCode(getReferCode());
        userDO.setStatus(UserStatusEnum.NORMAL.code());
        userDO.setAdminUserId(adminUserId);
        userDO.setAvatar("");
        userDO.setName(name);
        userDO.setSalt(PasswordEncryptor.generateSalt());
        userDO.setVipLevel(1); //暂时默认都是一级会员
        userDO.setSex(SexType.MALE.getCode()); //默认男
        userRepository.save(userDO);
        return userDO;
    }

    @Override
    public AppUserDO createAdminUser(Long adminUserId, UserTypeEnum userType, Long telegramUserId, String name) {
        AppUserDO userDO = new AppUserDO();
        userDO.setReferUserId(-1L);
        userDO.setReferChain("");
        userDO.setTelegramUserId(telegramUserId);
        userDO.setUserType(userType.getCode());
        userDO.setReferCode(getReferCode());
        userDO.setStatus(UserStatusEnum.NORMAL.code());
        userDO.setAdminUserId(adminUserId);
        userDO.setAvatar("");
        userDO.setName(name);
        userDO.setSalt(PasswordEncryptor.generateSalt());
        userDO.setVipLevel(1); //暂时默认都是一级会员
        userDO.setSex(SexType.MALE.getCode()); //默认男
        userRepository.save(userDO);
        return userDO;
    }

    @Override
    public AppUserDO getByReferCode(String referCode) {
        return userRepository.getByReferCode(referCode);
    }

    @Override
    public void updateById(AppUserDO update) {
        userRepository.updateById(update);
    }

    @Override
    public List<String> existAddr(List<String> addrList) {
        return userRepository.existAddr(addrList);
    }

    @Override
    public List<AppUserDO> listByIds(List<Long> ids) {
        return userRepository.listByIds(ids);
    }

    @Override
    public Map<Long, AppUserDO> mapByIds(List<Long> ids) {
        Map<Long, AppUserDO> userDOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(ids)) {
            List<AppUserDO> userList = this.listByIds(ids);
            if (CollectionUtils.isNotEmpty(userList)) {
                userDOMap = userList.stream().collect(Collectors.toMap(AppUserDO::getId, user -> user));
            }
        }
        return userDOMap;
    }

    private String getReferCode() {
        String referCode = RandomCodeUtils.genCode(6);
        while (null != userRepository.getByReferCode(referCode)) {
            referCode = RandomCodeUtils.genCode(6);
        }
        return referCode;
    }
}
