package com.nt.utils;

import com.nt.repository.user.domain.AppUserDO;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/27
 **/
public class ReferUserUtils {

    public static String buildReferChain(AppUserDO referUser) {
        if (StringUtils.isBlank(referUser.getReferChain())) {
            return referUser.getId() + ",";
        }
        return referUser.getReferChain() + referUser.getId() + ",";
    }

    public static List<Long> getAllReferUserIds(AppUserDO user) {
        if (StringUtils.isBlank(user.getReferChain())) {
            return new ArrayList<>();
        }
        String[] userIdStrArr = user.getReferChain().split(",");
        List<Long> userIds = new ArrayList<>();
        for (String userIdStr : userIdStrArr) {
            if (StringUtils.isNumeric(userIdStr)) {
                userIds.add(Long.parseLong(userIdStr));
            }
        }
        return userIds;
    }

}
