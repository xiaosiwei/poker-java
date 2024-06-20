package com.nt.facade;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.query.AppUserQueryParam;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.AdminMemberListRequestVO;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AdminMemberListResVO;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.chain.ChainUserWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.wallet.AppUserWalletLogRepository;
import com.nt.repository.wallet.AppUserWalletRepository;
import com.nt.repository.wallet.domain.AppUserWalletDO;
import com.nt.utils.AssertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 代理和管理员通用的facade放这里
 */
@Slf4j
@Service
public class AdminCommonFacade {
    @Resource
    private AppUserRepository appUserRepository;
    @Resource
    private AdminUserRepository adminUserRepository;
    @Resource
    private ChainUserWalletRepository chainUserWalletRepository;
    @Resource
    private AppUserWalletRepository appUserWalletRepository;
    @Resource
    private AppUserWalletLogRepository appUserWalletLogRepository;

    public PageResponseVO<AdminMemberListResVO> getMemberList(AdminTokenDTO tokenDTO, PageRequestVO<AdminMemberListRequestVO> request) {
        paramValidate(request);
        AppUserQueryParam param = buildAppUserDOParam(tokenDTO, request.getParam());
        IPage<AppUserDO> userDOPage = appUserRepository.pageByParam(param, request.getPage(), request.getPageSize());
        List<AppUserDO> userDOList = userDOPage.getRecords();
        if (CollectionUtils.isEmpty(userDOList)) {
            return new PageResponseVO<>();
        }

        // 做一些权限校验
        authValidate(tokenDTO, request.getParam(), userDOList);

        List<AdminMemberListResVO> resVOList = Lists.newArrayList();
        List<Long> userIds = Lists.transform(userDOList, AppUserDO::getId);
        List<Long> adminUserIds = userDOList.stream().map(AppUserDO::getAdminUserId).distinct().collect(Collectors.toList());
        List<Long> referUserIds = userDOList.stream().map(AppUserDO::getReferUserId).distinct().collect(Collectors.toList());
        Map<Long, AppUserDO> referUserMap = appUserRepository.mapByIds(referUserIds);
        Map<Long, AdminUserDO> adminUserDOMap = adminUserRepository.mapByIds(adminUserIds);
        Map<Long, ChainUserWalletDO> ercWalletMap = chainUserWalletRepository.mapByUserIdsAndProtocol(userIds, ProtocolTypeEnum.ERC);
        Map<Long, ChainUserWalletDO> trcWalletMap = chainUserWalletRepository.mapByUserIdsAndProtocol(userIds, ProtocolTypeEnum.TRC);
        Map<Long, AppUserWalletDO> usdtWalletMap = appUserWalletRepository.mapByUserIdsAndType(userIds, WalletTypeEnum.USDT);
        Map<Long, AppUserWalletDO> coinWalletMap = appUserWalletRepository.mapByUserIdsAndType(userIds, WalletTypeEnum.COIN);

        for (AppUserDO appUserDO : userDOList) {
            AdminMemberListResVO resVO = new AdminMemberListResVO();
            // name, referCode, telegramUserId, adminUserId, createTime, status, lastLoginTime
            BeanUtils.copyProperties(appUserDO, resVO);
            Long userId = appUserDO.getId();

            // 美元余额
            AppUserWalletDO usdtWalletDO = usdtWalletMap.get(userId);
            if (Objects.nonNull(usdtWalletDO)) {
                resVO.setUsdtBalance(usdtWalletDO.getBalance());
            }

            // 金币余额
            AppUserWalletDO coinWalletDO = coinWalletMap.get(userId);
            if (Objects.nonNull(coinWalletDO)) {
                resVO.setCoinBalance(coinWalletDO.getBalance());
            }

            // 代理商账号
            AdminUserDO adminUserDO = adminUserDOMap.get(appUserDO.getAdminUserId());
            if (Objects.nonNull(adminUserDO)) {
                resVO.setAdminUserName(adminUserDO.getUserName());
            }

            // 上级用户电报ID
            AppUserDO referUserDO = referUserMap.get(appUserDO.getReferUserId());
            if (Objects.nonNull(referUserDO)) {
                resVO.setReferUserTelegramId(referUserDO.getTelegramUserId());;
            }

            // 直推人数
            resVO.setLeaderMemberCount(appUserRepository.countByReferUserIds(Lists.newArrayList(userId)));

            // 累计充值
            resVO.setTotalChargeAmount(appUserWalletLogRepository.sumLogAmount(Lists.newArrayList(userId), WalletBizTypeEnum.USDT_CHARGE));

            // 累计提现
            resVO.setTotalWithdrawAmount(appUserWalletLogRepository.sumLogAmount(Lists.newArrayList(userId), WalletBizTypeEnum.WITHDRAW));

            // erc地址 && 余额
            ChainUserWalletDO ercWalletDO = ercWalletMap.get(userId);
            if (Objects.nonNull(ercWalletDO)) {
                resVO.setErcWalletAddress(ercWalletDO.getAddr());
                resVO.setErcBalance(ercWalletDO.getAmount());
            }

            // trc地址 && 余额
            ChainUserWalletDO trcWalletDO = trcWalletMap.get(userId);
            if (Objects.nonNull(trcWalletDO)) {
                resVO.setTrcWalletAddress(trcWalletDO.getAddr());
                resVO.setTrcBalance(trcWalletDO.getAmount());
            }

            resVOList.add(resVO);
        }

        PageResponseVO<AdminMemberListResVO> result = new PageResponseVO<>();
        result.setTotal(userDOPage.getTotal());
        result.setRecords(resVOList);
        return result;
    }

    private AppUserQueryParam buildAppUserDOParam(AdminTokenDTO tokenDTO, AdminMemberListRequestVO param) {
        UserTypeEnum userType = UserTypeEnum.byCode(tokenDTO.getUserType());
        // 如果是代理用户、代理运营，强制参数必须有 adminUserId
        // 先根据代理商账号设置，如果权限有问题，再做清洗
        AppUserQueryParam result = new AppUserQueryParam();
        if (StringUtils.isNotBlank(param.getAdminUserName())) {
            AdminUserDO adminUserDO = adminUserRepository.getByUserName(param.getAdminUserName());
            if (Objects.nonNull(adminUserDO)) {
                result.setAdminUserId(adminUserDO.getId());
            }
        }
        if (UserTypeEnum.AGENT.equals(userType)) {
            result.setAdminUserId(tokenDTO.getId());
        }
        if (UserTypeEnum.AGENT_OPERATOR.equals(userType)) {
            result.setAdminUserId(tokenDTO.getAdminUserId());
        }
        result.setTelegramUserId(param.getTelegramId());
        result.setName(param.getName());
        result.setLikeReferCode(param.getReferCode());
        result.setStatus(param.getStatus());
        result.setStartCreateTime(param.getStartCreateTime());
        result.setEndCreateTime(param.getEndCreateTime());
        result.setStartLastLoginTime(param.getStartLastLoginTime());
        result.setEndLastLoginTime(param.getEndLastLoginTime());

        // PS: 为代码逻辑清晰，这里直接获取userDOList，再校验权限
        // 参数有上级电报ID，先获取上级用户ID
        if (Objects.nonNull(param.getReferUserTelegramId())) {
            AppUserDO referUserDO = appUserRepository.getByTelegramId(param.getReferUserTelegramId());
            if (Objects.nonNull(referUserDO)) {
                result.setReferUserId(referUserDO.getId());
            }
        }

        // 参数有充值地址
        if (StringUtils.isNotBlank(param.getChainWalletAddress())) {
            ChainUserWalletDO chainUserWalletDO = chainUserWalletRepository.getByAddrAndProtocol(param.getChainWalletAddress(), null);
            if (Objects.nonNull(chainUserWalletDO)) {
                result.setId(chainUserWalletDO.getUserId());
            }
        }

        return result;
    }

    private void authValidate(AdminTokenDTO tokenDTO, AdminMemberListRequestVO request, List<AppUserDO> userDOList) {
        UserTypeEnum userType = UserTypeEnum.byCode(tokenDTO.getUserType());

        if (UserTypeEnum.MANAGER.equals(userType) || UserTypeEnum.MANAGER_OPERATOR.equals(userType)) {
            return;
        }

        Long adminUserId = UserTypeEnum.AGENT.equals(userType) ? tokenDTO.getId() : tokenDTO.getAdminUserId();

        // 修正adminUserId
        request.setAdminUserId(adminUserId);

        for (AppUserDO userDO : userDOList) {
            AssertUtils.equal(userDO.getAdminUserId(), adminUserId, IResponseStatusMsg.APIEnum.USER_AUTH_FAIL);
        }
    }

    private void paramValidate(PageRequestVO<AdminMemberListRequestVO> request) {
        AssertUtils.isTrue(Objects.nonNull(request.getParam()) && Objects.nonNull(request.getPage())
                && Objects.nonNull(request.getPageSize()), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.isTrue(request.getPageSize() <= 50, IResponseStatusMsg.APIEnum.PARAM_ERROR);
    }
}
