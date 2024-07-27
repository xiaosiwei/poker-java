package com.nt.facade;

import com.nt.common.enums.DividendBizTypeEnum;
import com.nt.common.enums.DividendLogStatus;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.domain.AppUserDividendConfDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.service.AppUserDividendConfService;
import com.nt.service.AppUserDividendLogService;
import com.nt.service.AppUserService;
import com.nt.utils.ReferUserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/5/29
 **/
@Component
@Slf4j
public class DividendFacade {

    @Resource
    private AppUserDividendConfService userDividendConfService;

    @Resource
    private AppUserDividendLogService dividendLogService;

    @Resource
    private AppUserService userService;

    @Resource
    private AdminUserRepository adminUserRepository;

    @Transactional(rollbackFor = Throwable.class)
    public void dividend(DividendBizTypeEnum bizType, String bizId, WalletTypeEnum walletType, Long userId, BigDecimal amount, BigDecimal platRate) {
        AppUserDO userDO = userService.getById(userId);

        if (CollectionUtils.isNotEmpty(dividendLogService.listByBizId(bizType.getCode(), bizId, userId))) {
            log.warn("already do dividend, bizTyp={}, bizId={}, userId={}", bizType, bizId, userId);
            return;
        }

        AdminUserDO adminUserDO = adminUserRepository.getById(userDO.getAdminUserId());

        if (null == adminUserDO || adminUserDO.getAppUserId() == null || adminUserDO.getAppUserId() < 0) {
            log.warn("admin user is null or has no appUserId, bizTyp={}, bizId={}, userId={}", bizType, bizId, userId);
            return;
        }

        AppUserDO proxyUser = userService.getById(adminUserDO.getAppUserId());

        AppUserDividendConfDO directConf = null == userDO.getReferUserId() ? null :  userDividendConfService.getByUserId(userDO.getReferUserId());

        //代理分红金额
        BigDecimal proxyAmount = amount;
        //直推
        BigDecimal directAmount = BigDecimal.ZERO;
        if (null != directConf && directConf.getDividendRate().compareTo(BigDecimal.ZERO) > 0) {
            // 直推分成 = 代理分成 * (直推比例 / 平台比例)
            directAmount = proxyAmount.multiply(directConf.getDividendRate().divide(platRate, 4, RoundingMode.DOWN));
            // 代理分成 = 代理分成 - 直推分成
            proxyAmount = proxyAmount.subtract(directAmount);
        }

        List<AppUserDividendLogDO> dividendLogList = new ArrayList<>();
        if (null != directConf && directAmount.compareTo(BigDecimal.ZERO) > 0) {
            AppUserDividendLogDO dividendLogDO = new AppUserDividendLogDO();
            dividendLogDO.setWalletType(walletType.code());
            dividendLogDO.setBizType(bizType.getCode());
            dividendLogDO.setBizId(bizId);
            dividendLogDO.setUserType(directConf.getUserType());
            dividendLogDO.setDividendRate(directConf.getDividendRate());
            dividendLogDO.setStatus(DividendLogStatus.INIT.getCode());
            dividendLogDO.setAmount(directAmount);
            dividendLogDO.setFromUserId(userId);
            dividendLogDO.setToUserId(directConf.getUserId());
            dividendLogDO.setAdminUserId(directConf.getAdminUserId());
            dividendLogList.add(dividendLogDO);
        }

        if (null != proxyUser && proxyAmount.compareTo(BigDecimal.ZERO) > 0) {
            AppUserDividendLogDO dividendLogDO = new AppUserDividendLogDO();
            dividendLogDO.setBizType(bizType.getCode());
            dividendLogDO.setBizId(bizId);
            dividendLogDO.setWalletType(walletType.code());
            dividendLogDO.setDividendRate(platRate); //PS 这里的比例可能扣除了用户的直推比例
            dividendLogDO.setStatus(DividendLogStatus.INIT.getCode());
            dividendLogDO.setAmount(proxyAmount);
            dividendLogDO.setFromUserId(userId);
            dividendLogDO.setToUserId(proxyUser.getId());
            dividendLogDO.setAdminUserId(proxyUser.getAdminUserId());
            dividendLogDO.setUserType(proxyUser.getUserType());
            dividendLogList.add(dividendLogDO);
        }

        dividendLogService.saveBatch(dividendLogList);
    }

}
