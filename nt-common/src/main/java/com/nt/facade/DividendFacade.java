package com.nt.facade;

import com.nt.common.enums.DividendBizTypeEnum;
import com.nt.common.enums.DividendLogStatus;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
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

    @Transactional(rollbackFor = Throwable.class)
    public void dividend(DividendBizTypeEnum bizType, String bizId, WalletTypeEnum walletType, Long userId, BigDecimal amount, BigDecimal platRate) {
        AppUserDO userDO = userService.getById(userId);

        if (CollectionUtils.isNotEmpty(dividendLogService.listByBizId(bizType.getCode(), bizId, userId))) {
            log.warn("已经进行过分成，无需再次执行, bizTyp={}, bizId={}, userId={}", bizType, bizId, userId);
            return;
        }

        List<Long> referUserIds = ReferUserUtils.getAllReferUserIds(userDO);

        if (CollectionUtils.isEmpty(referUserIds)) {
            log.warn("Do dividend -> has no refer users, userId={}, amount={}", userDO, amount);
            return;
        }

        List<AppUserDividendConfDO> dividendConfDOList = userDividendConfService.getByUserIds(referUserIds);
        // userId -> AppUserDividendConfDO
        Map<Long, AppUserDividendConfDO> dividendConfDOMap = CollectionUtils.isEmpty(dividendConfDOList) ? new HashMap<>() : dividendConfDOList.stream()
                .collect(Collectors.toMap(AppUserDividendConfDO::getUserId, conf -> conf));

        //顺序颠倒，从第一级用户开始往上推
        Collections.reverse(referUserIds);

        AppUserDividendConfDO directConf = null;

        AppUserDividendConfDO proxyConf = null;

        for (Long referUserId : referUserIds) {
            AppUserDividendConfDO tmpConf = dividendConfDOMap.get(referUserId);
            if (null == tmpConf) {
                continue;
            }
            if (null == directConf) {
                directConf = tmpConf;
            }
            if (UserTypeEnum.AGENT.equalByCode(tmpConf.getUserType())) {
                proxyConf = tmpConf;
                if (tmpConf.getUserId().equals(directConf.getUserId())) { //direct = proxy 忽略 direct
                    directConf = null;
                }
                break;
            }
        }

        //原始分红金额
        BigDecimal totalAmount = amount.divide(platRate, 4, RoundingMode.DOWN);

        BigDecimal proxyAmount = BigDecimal.ZERO;

        BigDecimal proxyRate = BigDecimal.ZERO;

        if (null != proxyConf && proxyConf.getDividendRate().compareTo(BigDecimal.ZERO) > 0) {
            //proxy amount
            proxyAmount = totalAmount.multiply(proxyConf.getDividendRate());
        }

        BigDecimal directAmount = BigDecimal.ZERO;
        if (null != directConf && directConf.getDividendRate().compareTo(BigDecimal.ZERO) > 0) {
            directAmount = totalAmount.multiply(directConf.getDividendRate());
            proxyAmount = proxyAmount.subtract(directAmount);
            proxyRate = proxyRate.subtract(directConf.getDividendRate());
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

        if (null != proxyConf && proxyAmount.compareTo(BigDecimal.ZERO) > 0) {
            AppUserDividendLogDO dividendLogDO = new AppUserDividendLogDO();
            dividendLogDO.setBizType(bizType.getCode());
            dividendLogDO.setBizId(bizId);
            dividendLogDO.setWalletType(walletType.code());
            dividendLogDO.setDividendRate(proxyRate); //PS 这里的比例可能扣除了用户的直推比例
            dividendLogDO.setStatus(DividendLogStatus.INIT.getCode());
            dividendLogDO.setAmount(proxyAmount);
            dividendLogDO.setFromUserId(userId);
            dividendLogDO.setToUserId(proxyConf.getUserId());
            dividendLogDO.setAdminUserId(proxyConf.getAdminUserId());
            dividendLogDO.setUserType(proxyConf.getUserType());
            dividendLogList.add(dividendLogDO);
        }
        dividendLogService.saveBatch(dividendLogList);
    }

}
