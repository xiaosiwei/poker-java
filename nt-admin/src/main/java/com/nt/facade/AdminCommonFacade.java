package com.nt.facade;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.holdem.*;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.query.*;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.*;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.*;
import com.nt.repository.admin.AdminGatherOrderRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.chain.ChainUserWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.user.AppUserDividendLogRepository;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.repository.wallet.AppOrderChainRepository;
import com.nt.repository.wallet.AppUserWalletLogRepository;
import com.nt.repository.wallet.AppUserWalletRepository;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.repository.wallet.domain.AppUserWalletDO;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import com.nt.repository.telegram.AppTelegramBotRepository;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PasswordEncryptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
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
    private AppUserWalletRepository appUserWalletRepository;
    @Resource
    private AppUserWalletLogRepository appUserWalletLogRepository;
    @Resource
    private AppOrderChainRepository appOrderChainRepository;
    @Resource
    private AdminGatherOrderRepository adminGatherOrderRepository;
    @Resource
    private HoldemTableRuleTemplateRepository holdemTableRuleTemplateRepository;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private AppTelegramBotRepository appTelegramBotRepository;
    @Resource
    private ChainUserWalletRepository chainUserWalletRepository;
    @Resource
    private GameRepository gameRepository;
    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private AppUserDividendLogRepository appUserDividendLogRepository;
    @Resource
    private PlayerActionRepository playerActionRepository;

    public PageResponseVO<AdminMemberListResVO> getMemberList(AdminTokenDTO tokenDTO, PageRequestVO<AdminMemberListRequestVO> request) {
        pageParamValidate(request);
        AppUserQueryParam param = buildAppUserDOParam(tokenDTO, request.getParam());
        IPage<AppUserDO> userDOPage = appUserRepository.pageByParam(param, request.getPage(), request.getPageSize());
        List<AppUserDO> userDOList = userDOPage.getRecords();
        if (CollectionUtils.isEmpty(userDOList)) {
            return new PageResponseVO<>();
        }

        // 做一些权限校验
        authValidate(tokenDTO, request.getParam());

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
            resVO.setUserId(userId);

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
                resVO.setReferUserTelegramId(referUserDO.getTelegramUserId());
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

    public PageResponseVO<AdminAgentListResVO> getAgentList(PageRequestVO<AdminAgentListRequestVO> request){
        pageParamValidate(request);
        AdminAgentListRequestVO param = request.getParam();

        AdminUserQueryParam queryParam=new AdminUserQueryParam();
        queryParam.setUserType(UserTypeEnum.AGENT.getCode());
        queryParam.setUserName(param.getUserName());
        queryParam.setName(param.getName());

        IPage<AdminUserDO> agentPage = adminUserRepository.pageByParam(queryParam,
                request.getPage(), request.getPageSize());

        List<AdminUserDO> agentDOList = agentPage.getRecords();

        PageResponseVO<AdminAgentListResVO> result = new PageResponseVO<>();
        if(agentDOList.isEmpty()){
            return result;
        }

        List<AdminAgentListResVO> resVOList = Lists.newArrayList();
        List<Long> userIds = Lists.transform(agentDOList, AdminUserDO::getId);

        Map<Long, AppTelegramBotDO> appTelegramBotDOMap = appTelegramBotRepository.mapByAdminUserIds(userIds);

        for (AdminUserDO adminUserDO : agentDOList) {
            AdminAgentListResVO resVO = new AdminAgentListResVO();

            BeanUtils.copyProperties(adminUserDO, resVO);
            Long userId = adminUserDO.getId();

            // Telegram机器人
            AppTelegramBotDO appTelegramBotDO = appTelegramBotDOMap.get(userId);
            if (Objects.nonNull(appTelegramBotDO)) {
                resVO.setTgBotName(appTelegramBotDO.getName());
                resVO.setTgBotUserName(appTelegramBotDO.getUsername());
                resVO.setTgBotToken(appTelegramBotDO.getToken());
            }

            //代理商推广人数
            resVO.setLeaderMemberCount(appUserRepository.countByAdminUserId(userId));

            resVOList.add(resVO);
        }

        result.setTotal(agentPage.getTotal());
        result.setRecords(resVOList);
        return result;
    }
    @Transactional(rollbackFor = Throwable.class)
    public boolean updateAgent(AdminAgentUpdateVO request){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        AssertUtils.notBlank(request.getName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Name mustn't be blank!");
        AssertUtils.notNull(request.getTelegramUserId(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "TelegramUserId mustn't be null!");
        AssertUtils.notNull(request.getDividendRate(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "DividendRate mustn't be null!");

        AssertUtils.notBlank(request.getTgBotToken(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "TgBotToken mustn't be blank!");
        AssertUtils.notBlank(request.getTgBotName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "TgBotName mustn't be blank!");
        AssertUtils.notBlank(request.getTgBotUserName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "TgBotUserName mustn't be blank!");

        AdminUserDO adminUserDO = new AdminUserDO();
        BeanUtils.copyProperties(request, adminUserDO);



        return  adminUserRepository.updateAgent(adminUserDO.getId(),adminUserDO.getName(),adminUserDO.getTelegramUserId(),adminUserDO.getDividendRate())
                &&
                appTelegramBotRepository.updateByUserId(adminUserDO.getId(),request.getTgBotToken(),request.getTgBotName(),request.getTgBotUserName());
    }


    public boolean updateAgentStatus(AdminAgentUpdateVO request){

        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        return  adminUserRepository.updateStatus(request.getId(),request.getStatus()==0?1:0,request.getStatus());
    }

    public boolean updateAgentPassword(AdminUserUpdatePasswordRequestVO request){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notBlank(request.getNewPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "NewPassword mustn't be blank!");
        String salt=PasswordEncryptor.generateSalt();

        AdminUserQueryParam queryParam=new AdminUserQueryParam();
        queryParam.setId(request.getId());
        queryParam.setSalt(salt);
        queryParam.setLoginPassword(PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
        queryParam.setUserType(UserTypeEnum.AGENT.getCode());

        return  adminUserRepository.updateAdminUserPassword(queryParam);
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
        result.setTelegramUserId(param.getTelegramUserId());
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

    public PageResponseVO<AdminMemberBalanceListResVO> getMemberBalanceDetailList(AdminTokenDTO tokenDTO, PageRequestVO<AdminMemberBalanceListRequestVO> request) {
        pageParamValidate(request);
        authValidate(tokenDTO, request.getParam());

        // 根据telegramId和name获得可能用户ID
        AdminMemberBalanceListRequestVO param = request.getParam();
        List<Long> userIds = queryUserIds(param);

        // 分页获取日志
        AppUserWalletLogQueryParam logQueryParam = new AppUserWalletLogQueryParam();
        logQueryParam.setAdminUserId(param.getAdminUserId());
        logQueryParam.setUserIds(userIds);
        logQueryParam.setBizType(param.getBizType());
        logQueryParam.setStartCreateTime(param.getStartCreateTime());
        logQueryParam.setEndCreateTime(param.getEndCreateTime());
        IPage<AppUserWalletLogDO> logDOIPage = appUserWalletLogRepository.pageByParam(logQueryParam, request.getPage(), request.getPageSize());

        // 填充返回数据
        PageResponseVO<AdminMemberBalanceListResVO> result = new PageResponseVO<>();
        result.setTotal(logDOIPage.getTotal());
        List<AppUserWalletLogDO> logDOS = logDOIPage.getRecords();
        if (!CollectionUtils.isEmpty(logDOS)) {
            List<Long> logUserIds = logDOS.stream().map(AppUserWalletLogDO::getUserId).distinct().collect(Collectors.toList());
            List<Long> adminUserIds = logDOS.stream().map(AppUserWalletLogDO::getAdminUserId).distinct().collect(Collectors.toList());
            Map<Long, AppUserDO> userDOMap = appUserRepository.mapByIds(logUserIds);
            Map<Long, AdminUserDO> adminUserDOMap = adminUserRepository.mapByIds(adminUserIds);
            List<AdminMemberBalanceListResVO> resVOS = Lists.newArrayList();
            for (AppUserWalletLogDO logDO : logDOS) {
                AdminMemberBalanceListResVO resVO = new AdminMemberBalanceListResVO();
                // type, bizType, walletType, opAmount, beforeAmount, afterAmount, createTime
                BeanUtils.copyProperties(logDO, resVO);
                // TODO: 这里可能要按类型区分
                resVO.setExtOrderId(logDO.getBizId());

                // name, telegramId
                AppUserDO userDO = userDOMap.get(logDO.getUserId());
                if (Objects.nonNull(userDO)) {
                    resVO.setTelegramId(userDO.getTelegramUserId());
                    resVO.setName(userDO.getName());
                }

                // adminUserid, adminUserName
                AdminUserDO adminUserDO = adminUserDOMap.get(logDO.getAdminUserId());
                if (Objects.nonNull(adminUserDO)) {
                    resVO.setAdminUserId(adminUserDO.getId());
                    resVO.setAdminUserName(adminUserDO.getUserName());
                }

                resVOS.add(resVO);
            }
            result.setRecords(resVOS);
        }

        return result;
    }

    public PageResponseVO<AdminMemberChainOrderResVO> getMemberOrderChainList(
            AdminTokenDTO tokenDTO, PageRequestVO<AdminMemberOrderChainListRequestVO> request, Integer orderChainType) {
        pageParamValidate(request);
        authValidate(tokenDTO, request.getParam());

        AdminMemberOrderChainListRequestVO param = request.getParam();

        if(Objects.nonNull(param.getTelegramId())){
            param.setTelegramUserId(param.getTelegramId());
        }
        List<Long> queryUserIds = queryUserIds(param);
        if(
                (Objects.nonNull(param.getTelegramId())||StringUtils.length(param.getName()) > 4)
        &&org.apache.commons.collections4.CollectionUtils.isEmpty(queryUserIds)
        )
        {
            return new PageResponseVO<>();
        }

        AppChainOrderQueryParam queryParam = new AppChainOrderQueryParam();
        BeanUtils.copyProperties(param, queryParam);
        queryParam.setUserIds(queryUserIds);
        queryParam.setOrderType(orderChainType);
        IPage<ChainChainOrderDO> orderChainDOIPage = appOrderChainRepository.pageByParam(queryParam, request.getPage(), request.getPageSize());
        List<ChainChainOrderDO> orderChainDOS = orderChainDOIPage.getRecords();

        PageResponseVO<AdminMemberChainOrderResVO> result = new PageResponseVO<>();
        result.setTotal(orderChainDOIPage.getTotal());
        if (CollectionUtils.isEmpty(orderChainDOS)) {
            return result;
        }

        List<AdminMemberChainOrderResVO> resultRecords = Lists.newArrayList();
        List<Long> userIds = orderChainDOS.stream().map(ChainChainOrderDO::getUserId).distinct().collect(Collectors.toList());
        List<Long> adminUserIds = orderChainDOS.stream().map(ChainChainOrderDO::getAdminUserId).distinct().collect(Collectors.toList());
        Map<Long, AppUserDO> userDOMap = appUserRepository.mapByIds(userIds);
        Map<Long, AdminUserDO> adminUserDOMap = adminUserRepository.mapByIds(adminUserIds);
        // 充值列表需要展示美元余额
        Map<Long, AppUserWalletDO> appUserWalletDOMapUSDT = appUserWalletRepository.mapByUserIdsAndType(userIds, WalletTypeEnum.USDT);
        for (ChainChainOrderDO orderChainDO : orderChainDOS) {
            AdminMemberChainOrderResVO resVO = new AdminMemberChainOrderResVO();
            BeanUtils.copyProperties(orderChainDO, resVO);


            Long orderUserId = orderChainDO.getUserId();
            AppUserDO userDO = userDOMap.get(orderUserId);
            if (Objects.nonNull(userDO)) {
                resVO.setTelegramId(userDO.getTelegramUserId());
                resVO.setName(userDO.getName());
                // 美元余额
                AppUserWalletDO walletDO = appUserWalletDOMapUSDT.get(userDO.getId());
                resVO.setBalanceUSDT(walletDO.getBalance());
            }

            AdminUserDO orderAdminUserDO = adminUserDOMap.get(userDO.getAdminUserId());
            if (Objects.nonNull(orderAdminUserDO)) {
                resVO.setAdminUserName(Optional.ofNullable(orderAdminUserDO.getName()).orElse(Strings.EMPTY));
            }


            // 累计充值
            resVO.setTotalChargeAmount(appUserWalletLogRepository.sumLogAmount(Lists.newArrayList(orderUserId), WalletBizTypeEnum.USDT_CHARGE));

            // 累计提现
            resVO.setTotalWithdrawAmount(appUserWalletLogRepository.sumLogAmount(Lists.newArrayList(orderUserId), WalletBizTypeEnum.WITHDRAW));
            resultRecords.add(resVO);
        }
        result.setRecords(resultRecords);

        return result;
    }

    public void pageParamValidate(PageRequestVO<?> request) {
        AssertUtils.isTrue(Objects.nonNull(request.getParam()) && Objects.nonNull(request.getPage())
                && Objects.nonNull(request.getPageSize()), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.isTrue(request.getPageSize() <= 50, IResponseStatusMsg.APIEnum.PARAM_ERROR);
    }

    private void authValidate(AdminTokenDTO tokenDTO, AdminBaseRequestVO request) {
        UserTypeEnum userType = UserTypeEnum.byCode(tokenDTO.getUserType());

        if (UserTypeEnum.MANAGER.equals(userType) || UserTypeEnum.MANAGER_OPERATOR.equals(userType)) {
            if (StringUtils.isNotBlank(request.getAdminUserName())) {
                AdminUserDO adminUserDO = adminUserRepository.getByUserName(request.getAdminUserName());
                if (Objects.nonNull(adminUserDO)) {
                    request.setAdminUserId(adminUserDO.getAdminUserId());
                }
            }
            return;
        }

        Long adminUserId = UserTypeEnum.AGENT.equals(userType) ? tokenDTO.getId() : tokenDTO.getAdminUserId();

        // 修正adminUserId
        request.setAdminUserId(adminUserId);
    }

    private List<Long> queryUserIds(AdminBaseRequestVO request) {
        AppUserQueryParam userQueryParam = new AppUserQueryParam();
        userQueryParam.setTelegramUserId(request.getTelegramUserId());
        userQueryParam.setAdminUserId(request.getAdminUserId());
        if (StringUtils.length(request.getName()) > 4) {
            userQueryParam.setName(request.getName());
        }
        List<AppUserDO> appUserDOs = appUserRepository.listByParam(userQueryParam);
        return Lists.transform(appUserDOs, AppUserDO::getId);
    }

    private List<Long> queryTableIds(TableQueryParam queryParam) {
        List<TableDO> tableDOs = tableRepository.listByParam(queryParam);
        return Lists.transform(tableDOs, TableDO::getId);
    }

    public PageResponseVO<AdminChainUserWalletListResVO> getMemberChainWalletList(
            AdminTokenDTO tokenDTO, PageRequestVO<AdminChainUserWalletListRequestVO> request) {
        pageParamValidate(request);
        authValidate(tokenDTO, request.getParam());

        AdminChainUserWalletListRequestVO param = request.getParam();
        List<Long> queryUserIds = queryUserIds(param);

        ChainUserWalletQueryParam walletQueryParam = new ChainUserWalletQueryParam();
        BeanUtils.copyProperties(param, walletQueryParam);
        walletQueryParam.setUserIds(queryUserIds);

        IPage<ChainUserWalletDO> walletDOIPage = chainUserWalletRepository.pageByParam(
                walletQueryParam, request.getPage(), request.getPageSize());

        PageResponseVO<AdminChainUserWalletListResVO> result = new PageResponseVO<>();
        result.setTotal(walletDOIPage.getTotal());
        List<ChainUserWalletDO> walletDOS = walletDOIPage.getRecords();
        if (CollectionUtils.isEmpty(walletDOS)) {
            return result;
        }

        // 获得所有需要的用户信息，用于回填昵称和tgId
        // 获得所有需要的代理信息，用于回填名称
        List<AdminChainUserWalletListResVO> resVOList = Lists.newArrayList();
        List<Long> userIds = Lists.transform(walletDOS, ChainUserWalletDO::getUserId);
        List<Long> adminUserIds = walletDOS.stream().map(ChainUserWalletDO::getAdminUserId).distinct().collect(Collectors.toList());
        Map<Long, AppUserDO> userDOMap = appUserRepository.mapByIds(userIds);
        Map<Long, AdminUserDO> adminUserDOMap = adminUserRepository.mapByIds(adminUserIds);

        for (ChainUserWalletDO walletDO : walletDOS) {
            AdminChainUserWalletListResVO resVO = new AdminChainUserWalletListResVO();
            BeanUtils.copyProperties(walletDO, resVO);

            // 昵称和telegramId
            AppUserDO appUserDO = userDOMap.get(walletDO.getUserId());
            if (Objects.nonNull(appUserDO)) {
                resVO.setUserTelegramId(appUserDO.getTelegramUserId());
                resVO.setName(appUserDO.getName());
            }

            // 代理昵称
            AdminUserDO adminUserDO = adminUserDOMap.get(walletDO.getAdminUserId());
            if (Objects.nonNull(adminUserDO)) {
                resVO.setAdminUserName(Optional.ofNullable(adminUserDO.getName()).orElse(Strings.EMPTY));
            }

            resVOList.add(resVO);
        }

        result.setRecords(resVOList);
        return result;
    }

    public PageResponseVO<AdminGatherOrderListResVO> getMemberGatherOrderList(
            AdminTokenDTO tokenDTO, PageRequestVO<AdminGatherOrderListRequestVO> request) {
        pageParamValidate(request);
        authValidate(tokenDTO, request.getParam());

        AdminGatherOrderListRequestVO param = request.getParam();
        AdminGatherOrderQueryParam queryParam = new AdminGatherOrderQueryParam();
        BeanUtils.copyProperties(param, queryParam);

        IPage<AdminGatherOrderDO> orderDOIPage = adminGatherOrderRepository.pageByParam(
                queryParam, request.getPage(), request.getPageSize());

        PageResponseVO<AdminGatherOrderListResVO> result = new PageResponseVO<>();
        result.setTotal(orderDOIPage.getTotal());
        List<AdminGatherOrderDO> orderDOS = orderDOIPage.getRecords();
        if (CollectionUtils.isEmpty(orderDOS)) {
            return result;
        }

        List<AdminGatherOrderListResVO> resVOS = Lists.newArrayList();
        List<Long> userIds = Lists.transform(orderDOS, AdminGatherOrderDO::getFromUserId);
        List<Long> adminUserIds = orderDOS.stream().map(AdminGatherOrderDO::getAdminUserId).distinct().collect(Collectors.toList());
        Map<Long, AppUserDO> userDOMap = appUserRepository.mapByIds(userIds);
        Map<Long, AdminUserDO> adminUserDOMap = adminUserRepository.mapByIds(adminUserIds);
        Map<Long, ChainUserWalletDO> ercWalletMap = chainUserWalletRepository.mapByUserIdsAndProtocol(userIds, ProtocolTypeEnum.ERC);
        Map<Long, ChainUserWalletDO> trcWalletMap = chainUserWalletRepository.mapByUserIdsAndProtocol(userIds, ProtocolTypeEnum.TRC);
        for (AdminGatherOrderDO orderDO : orderDOS) {
            AdminGatherOrderListResVO resVO = new AdminGatherOrderListResVO();
            BeanUtils.copyProperties(orderDO, resVO);

            AppUserDO appUserDO = userDOMap.get(orderDO.getFromUserId());
            if (Objects.nonNull(appUserDO)) {
                resVO.setUserTelegramId(appUserDO.getTelegramUserId());
                resVO.setName(appUserDO.getName());
            }

            AdminUserDO adminUserDO = adminUserDOMap.get(orderDO.getAdminUserId());
            if (Objects.nonNull(adminUserDO)) {
                resVO.setAdminUserName(Optional.ofNullable(adminUserDO.getName()).orElse(Strings.EMPTY));
            }

            ChainUserWalletDO chainUserWalletDO = ProtocolTypeEnum.ERC.equalByCode(orderDO.getProtocol()) ?
                    ercWalletMap.get(orderDO.getFromUserId()) : trcWalletMap.get(orderDO.getFromUserId());
            resVO.setBalance(chainUserWalletDO.getAmount());

            resVOS.add(resVO);
        }

        result.setRecords(resVOS);
        return result;
    }

    public PageResponseVO<AdminHoldemTableRuleTemplateListResVO> getHoldemTableRuleTemplateList(PageRequestVO<AdminHoldemTableRuleTemplateListRequestVO> request) {
        pageParamValidate(request);

        HoldemTableRuleTemplateQueryParam param = new HoldemTableRuleTemplateQueryParam();
        param.setTableType(request.getParam().getTableType());
        param.setTableScale(request.getParam().getTableScale());
        param.setWalletType(request.getParam().getWalletType());
        param.setId(request.getParam().getId());
        IPage<HoldemTableRuleTemplateDO> templateDOIPage = holdemTableRuleTemplateRepository.pageByParam(param, request.getPage(), request.getPageSize());

        PageResponseVO<AdminHoldemTableRuleTemplateListResVO> result = new PageResponseVO<>();
        result.setTotal(templateDOIPage.getTotal());
        List<HoldemTableRuleTemplateDO> templateDOS = templateDOIPage.getRecords();
        if (CollectionUtils.isEmpty(templateDOS)) {
            return result;
        }

        result.setRecords(templateDOS.stream().map(o -> {
            AdminHoldemTableRuleTemplateListResVO resVO = new AdminHoldemTableRuleTemplateListResVO();
            BeanUtils.copyProperties(o, resVO);
            // 2-4人抽水上限; 5-8人抽水上限
            Map<Integer, BigDecimal> maxDividendMap = JacksonUtils.parseMap(o.getMaxDividendAmount(), Integer.class, BigDecimal.class);
            resVO.setMaxDividendAmount24(maxDividendMap.get(2));
            resVO.setMaxDividendAmount58(maxDividendMap.get(5));

            return resVO;
        }).collect(Collectors.toList()));

        return result;
    }

    public PageResponseVO<AdminHoldemTableListResVO> getHoldemTableList(PageRequestVO<AdminHoldemTableListRequestVO> request) {
        pageParamValidate(request);
        AdminHoldemTableListRequestVO param = request.getParam();
        authValidate(AdminServletUtils.getUserLogin(), param);

        TableQueryParam queryParam = new TableQueryParam();
        queryParam.setAdminUserId(param.getAdminUserId());
        queryParam.setId(request.getParam().getTableId());
        queryParam.setWalletType(param.getWalletType());
        queryParam.setStatus(param.getStatus());
        queryParam.setTableNo(param.getTableNo());

        // 因为模式和级别问题，暂时先内存分页
        List<TableDO> tableDOS = tableRepository.listByParam(queryParam);
        PageResponseVO<AdminHoldemTableListResVO> result = new PageResponseVO<>();
        if (CollectionUtils.isEmpty(tableDOS)) {
            result.setTotal(0l);
            return result;
        }

        result.setTotal(Long.valueOf(tableDOS.size()));
        List<TableDO> subTableDOs = tableDOS.stream().filter(o -> {
                    if (Objects.nonNull(param.getTableType())) {
                        return param.getTableType().equals(o.getTableType());
                    }
                    if (Objects.nonNull(param.getTableScale())) {
                        return param.getTableScale().equals(o.getTableScale());
                    }
                    return true;
                }).skip((request.getPage() - 1)  * request.getPageSize())
                .limit(request.getPageSize()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(subTableDOs)) {
            return result;
        }

        Map<Long, TableRuleDO> tableRuleDOMap = tableRuleRepository.mapByIds(
                subTableDOs.stream().map(TableDO::getTableRuleId).collect(Collectors.toList()));
        List<AdminHoldemTableListResVO> resVOS = Lists.newArrayList();
        for (TableDO tableDO : subTableDOs) {
            AdminHoldemTableListResVO resVO = new AdminHoldemTableListResVO();
            BeanUtils.copyProperties(tableDO, resVO);

            AdminHoldemTableRuleResVO ruleResVO = new AdminHoldemTableRuleResVO();
            TableRuleDO tableRuleDO = tableRuleDOMap.get(tableDO.getTableRuleId());
            BeanUtils.copyProperties(tableRuleDO, ruleResVO);
            HoldemTableRuleBO bizValueBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
            ruleResVO.setBizValueBO(bizValueBO);
            resVO.setTableRuleResVO(ruleResVO);

            resVOS.add(resVO);
        }
        result.setRecords(resVOS);

        return result;
    }

    /**
     * 目前只更新桌子状态，所有游戏通用
     * @param request
     * @return
     */
    public Boolean updateTable(AdminHoldemTableListRequestVO request) {
        AssertUtils.notNull(request.getTableId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getStatus(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        List<PlayerDO> playerDOS = playerRepository.listAllByTableId(request.getTableId());
        AssertUtils.isEmpty(playerDOS, IResponseStatusMsg.APIEnum.STATUS_ERROR, "Please wait for no one in table!");

        TableDO updateDO = new TableDO();
        updateDO.setId(request.getTableId());
        updateDO.setStatus(request.getStatus());
        return tableRepository.updateById(updateDO);
    }

    public PageResponseVO<AdminHoldemGameListResVO> getHoldemGameList(PageRequestVO<AdminGameListRequestVO> request) {
        pageParamValidate(request);
        AdminGameListRequestVO param = request.getParam();
        authValidate(AdminServletUtils.getUserLogin(), param);

        TableQueryParam tableQueryParam=new TableQueryParam();
        tableQueryParam.setTableNo(param.getTableNo());
        List<Long> tableIds = queryTableIds(tableQueryParam);

        if(Objects.nonNull(param.getTableNo())&&org.apache.commons.collections4.CollectionUtils.isEmpty(tableIds)){
            return new PageResponseVO<>();
        }



        // 只查结束了的游戏
        GameQueryParam queryParam = new GameQueryParam();
        BeanUtils.copyProperties(param, queryParam);
        queryParam.setStatus(GameStatus.CLOSE.getCode());
        queryParam.setWalletType(param.getWalletType());
        queryParam.setTableIds(tableIds);
        IPage<GameDO> gameDOIPage = gameRepository.pageByParam(queryParam, request.getPage(), request.getPageSize());

        PageResponseVO<AdminHoldemGameListResVO> result = new PageResponseVO<>();
        result.setTotal(gameDOIPage.getTotal());
        List<GameDO> gameDOS = gameDOIPage.getRecords();
        if (CollectionUtils.isEmpty(gameDOS)) {
            return result;
        }

        // 获得所有table
        Map<Long, TableDO> tableDOMap = tableRepository.mapByIds(Lists.transform(gameDOS, GameDO::getTableId));
        // 获得所有tableRule
        Map<Long, TableRuleDO> tableRuleDOMap = tableRuleRepository.mapByIds(
                tableDOMap.values().stream().map(TableDO::getTableRuleId).collect(Collectors.toList()));
        Map<Long, Long> gamePlayerNumMap = gamePlayerRelationRepository.countByGameIds(Lists.transform(gameDOS, GameDO::getId));
        List<AdminHoldemGameListResVO> resVOS = Lists.newArrayList();
        for (GameDO gameDO : gameDOS) {
            AdminHoldemGameListResVO resVO = new AdminHoldemGameListResVO();
            BeanUtils.copyProperties(gameDO, resVO);

            // 保险、下注总额
            HoldemGameBO holdemGameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
            resVO.setTotalInsuranceAmount(holdemGameBO.getIncrPayAmount());
            resVO.setPot(holdemGameBO.getPot());

            // 模式、级别、大盲、小盲、枪口、前注
            TableDO tableDO = tableDOMap.get(gameDO.getTableId());
//            HoldemTableBO tableBO = JacksonUtils.parseObject(tableDO.getBizValue(), HoldemTableBO.class);
            resVO.setTableType(tableDO.getTableType());
            resVO.setTableScale(tableDO.getTableScale());
            resVO.setTableNo(tableDO.getTableNo());
            TableRuleDO tableRuleDO = tableRuleDOMap.get(tableDO.getTableRuleId());
            HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
            resVO.setSmallBlindAmount(tableRuleBO.getSmallBlindAmount());
            resVO.setBigBlindAmount(tableRuleBO.getBigBlindAmount());
            resVO.setGunAmount(tableRuleBO.getGunAmount());
            resVO.setAnte(tableRuleBO.getAnte());

            // 人数
            resVO.setPlayerNum(gamePlayerNumMap.get(gameDO.getId()));

            resVOS.add(resVO);
        }
        result.setRecords(resVOS);

        return result;
    }

    public AdminHoldemGameDetailResVO getHoldemGameDetail(AdminTokenDTO userLogin, AdminGameIdRequestVO request) {
        GameDO gameDO = gameRepository.getById(request.getGameId());
        if (Objects.isNull(gameDO)
                || (!UserTypeEnum.MANAGER.equalByCode(userLogin.getUserType())
                && !UserTypeEnum.MANAGER_OPERATOR.equalByCode(userLogin.getUserType())
                && !gameDO.getAdminUserId().equals(userLogin.getAdminUserId()))) {
            return new AdminHoldemGameDetailResVO();
        }

        List<GamePlayerRelationDO> relationDOS = gamePlayerRelationRepository.listByGameId(gameDO.getId());
        Map<Long, AppUserDO> appUserDOMap = appUserRepository.mapByIds(Lists.transform(relationDOS, GamePlayerRelationDO::getUserId));

        AdminHoldemGameDetailResVO result = new AdminHoldemGameDetailResVO();
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        // 公牌
        result.setCommunityCards(gameBO.getCommunityCards());
        result.setPlayers(buildHoldemGameDetailPlayers(gameDO, relationDOS, appUserDOMap));
        result.setPlayerActions(buildHoldemGameDetailPlayerActions(gameDO, relationDOS, appUserDOMap));
        return result;
    }

    private List<AdminHoldemGamePlayerActionListResVO> buildHoldemGameDetailPlayerActions(
            GameDO gameDO, List<GamePlayerRelationDO> relationDOS, Map<Long, AppUserDO> appUserDOMap) {
        List<PlayerActionDO> playerActionDOS = playerActionRepository.listByGameId(gameDO.getId());
        List<AdminHoldemGamePlayerActionListResVO> result = Lists.newArrayList();
        Map<Long, GamePlayerRelationDO> relationDOMap =
                relationDOS.stream().collect(Collectors.toMap(GamePlayerRelationDO::getPlayerId, Function.identity()));
        for (PlayerActionDO playerActionDO : playerActionDOS) {
            AppUserDO userDO = appUserDOMap.get(playerActionDO.getUserId());

            GamePlayerRelationDO relationDO = relationDOMap.get(playerActionDO.getPlayerId());
            HoldemGamePlayerBO holdemGamePlayerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
            HoldemPlayerActionBO playerActionBO = JacksonUtils.parseObject(playerActionDO.getBizValue(), HoldemPlayerActionBO.class);

            AdminHoldemGamePlayerActionListResVO resVO = new AdminHoldemGamePlayerActionListResVO();
            resVO.setTelegramUserId(userDO.getTelegramUserId());
            resVO.setName(userDO.getName());
            resVO.setAvatar(userDO.getAvatar());
            resVO.setOpChipAmount(playerActionDO.getOpChipAmount());
            resVO.setPlayerAction(playerActionBO.getAction());
            resVO.setGameStage(playerActionBO.getGameStage());
            resVO.setHoldCards(holdemGamePlayerBO.getHoldCards());
            resVO.setActionTime(playerActionDO.getCreateTime());

            result.add(resVO);
        }
        return result;
    }

    private List<AdminHoldemGamePlayerListResVO> buildHoldemGameDetailPlayers(GameDO gameDO, List<GamePlayerRelationDO> relationDOS, Map<Long, AppUserDO> appUserDOMap) {
        // 获得直推、代理分润情况
        List<AppUserDividendLogDO> dividendLogDOS = appUserDividendLogRepository.listByBizId(gameDO.getId().toString());
        Map<String, BigDecimal> dividendLogMap = Maps.newHashMap();
        for (AppUserDividendLogDO dividendLogDO : dividendLogDOS) {
            String key = dividendLogDO.getFromUserId() + "_" + dividendLogDO.getUserType();
            dividendLogMap.put(key, dividendLogDO.getAmount());
        }

        List<AdminHoldemGamePlayerListResVO> result = Lists.newArrayList();
        for (GamePlayerRelationDO relationDO : relationDOS) {
            HoldemGamePlayerBO gamePlayerBO = new HoldemGamePlayerBO();
            if (StringUtils.isNotBlank(relationDO.getBizValue())) {
                gamePlayerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
            }

            AdminHoldemGamePlayerListResVO resVO = new AdminHoldemGamePlayerListResVO();
            // 玩家基础信息
            AppUserDO appUserDO = appUserDOMap.get(relationDO.getUserId());
            resVO.setTelegramUserId(appUserDO.getTelegramUserId());
            resVO.setName(appUserDO.getName());
            resVO.setAvatar(appUserDO.getAvatar());

            // 注额和保险
            resVO.setCurrentBet(gamePlayerBO.getCurrentBet());
            resVO.setIncrPayAmount(gamePlayerBO.getIncrPayAmount());
            resVO.setIncrOddsAmount(gamePlayerBO.getIncrOddsAmount());

            // 游戏收入、赢家
            if (StringUtils.isNotBlank(gameDO.getBizValue())) {
                HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
                if (Objects.nonNull(gameBO)) {
                    List<GameSettlementBO.GameWinnerInfo> winners = gameBO.getWinners();
                    if (!CollectionUtils.isEmpty(winners)) {
                        for (GameSettlementBO.GameWinnerInfo winner : winners) {
                            if (relationDO.getPlayerId().equals(winner.getPlayerId())) {
                                resVO.setIsWinner(true);
                                resVO.setGameWinAmount(winner.getAmount());
                            }
                        }
                    }
                }
            }

            // 实际收入 (游戏收入 - 游戏注额 + 保险收入 - 保险注额)
            resVO.setActualWinAmount(resVO.getGameWinAmount().subtract(resVO.getCurrentBet())
                    .add(resVO.getIncrOddsAmount()).subtract(resVO.getIncrPayAmount()));

            // 直推分红、代理分红
            resVO.setDividendAmountRefer(dividendLogMap.getOrDefault(relationDO.getUserId() + "_" + UserTypeEnum.NORMAL.getCode(), BigDecimal.ZERO));
            resVO.setDividendAmountAgent(dividendLogMap.getOrDefault(relationDO.getUserId() + "_" + UserTypeEnum.NORMAL.getCode(), BigDecimal.ZERO));

            result.add(resVO);
        }

        return result;
    }
}
