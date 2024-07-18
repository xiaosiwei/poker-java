package com.nt.facade;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.enums.UserConfigType;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.TableHelper;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.query.AdminSubUserQueryParam;
import com.nt.model.query.AdminUserQueryParam;
import com.nt.model.req.admin.*;
import com.nt.model.res.admin.AdminChargeConfigResVO;
import com.nt.model.res.admin.AdminCustomResVO;
import com.nt.model.res.admin.AdminGatherConfigResVO;
import com.nt.model.res.admin.AdminWithdrawConfigResVO;
import com.nt.repository.admin.AdminChargeConfigRepository;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.AdminWithdrawConfigRepository;
import com.nt.repository.admin.domain.*;
import com.nt.repository.chain.ChainGatherWalletRepository;
import com.nt.repository.chain.domain.ChainGatherWalletDO;
import com.nt.repository.game.HoldemTableRuleTemplateRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AdminConfigService;
import com.nt.service.ChainGatherService;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PasswordEncryptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AgentFacade {
    @Resource
    private AdminUserRepository adminUserRepository;
    @Resource
    private AdminSubUserRepository adminSubUserRepository;
    @Resource
    private LoginLogoutFacade loginLogoutFacade;
    @Resource
    private AdminWithdrawConfigRepository adminWithdrawConfigRepository;
    @Resource
    private AdminChargeConfigRepository adminChargeConfigRepository;
    @Resource
    private AppUserRepository appUserRepository;
    @Resource
    private ChainGatherService chainGatherService;
    @Resource
    private HoldemTableRuleTemplateRepository holdemTableRuleTemplateRepository;
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private TableHelper tableHelper;

    @Resource
    private ChainGatherWalletRepository chainGatherWalletRepository;

    @Resource
    private AdminConfigService userConfigService;

    public Boolean createOperator(CreateSubAdminRequestVO request) {
        AssertUtils.notBlank(request.getName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Name mustn't be blank!");
        AssertUtils.notBlank(request.getUserName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Username mustn't be blank!");
        AssertUtils.notBlank(request.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "LoginPassword mustn't be blank!");
        loginLogoutFacade.validateUsernameDuplicate(request.getUserName());

        AdminSubUserDO adminSubUserDO = new AdminSubUserDO();
        adminSubUserDO.setUserName(request.getUserName());
        adminSubUserDO.setSalt(PasswordEncryptor.generateSalt());
        adminSubUserDO.setLoginPassword(PasswordEncryptor.hashPassword(request.getLoginPassword(), adminSubUserDO.getSalt()));
        adminSubUserDO.setName(request.getName());
        adminSubUserDO.setAdminUserId(AdminServletUtils.getUserLogin().getAdminUserId());
        adminSubUserDO.setStatus(1);
        adminSubUserDO.setUserType(UserTypeEnum.AGENT_OPERATOR.getCode());

        return adminSubUserRepository.save(adminSubUserDO);
    }


    public boolean updateAgentPassword(AdminTokenDTO tokenDTO, AdminUserUpdatePasswordRequestVO request) {
        AssertUtils.notNull(request.getOldPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getNewPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        if (Objects.equals(tokenDTO.getUserType(), UserTypeEnum.AGENT.getCode())) {
            AdminUserDO adminUserDO = adminUserRepository.getByUserName(tokenDTO.getUserName());
            AssertUtils.notNull(adminUserDO, IResponseStatusMsg.APIEnum.PARAM_ERROR);

            String oldPassword = PasswordEncryptor.hashPassword(request.getOldPassword(), adminUserDO.getSalt());
            AssertUtils.equal(oldPassword, adminUserDO.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Password error!");

            //覆盖旧盐值，修改密码
            String salt = PasswordEncryptor.generateSalt();

            AdminUserQueryParam queryParam = new AdminUserQueryParam();
            queryParam.setId(request.getId());
            queryParam.setSalt(salt);
            queryParam.setLoginPassword(PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
            queryParam.setUserType(UserTypeEnum.AGENT.getCode());

            return adminUserRepository.updateAdminUserPassword(queryParam);
        } else if (Objects.equals(tokenDTO.getUserType(), UserTypeEnum.AGENT_OPERATOR.getCode())) {
            AdminSubUserDO adminSubUserDO = adminSubUserRepository.getByUserName(tokenDTO.getUserName());
            AssertUtils.notNull(adminSubUserDO, IResponseStatusMsg.APIEnum.PARAM_ERROR);

            String oldPassword = PasswordEncryptor.hashPassword(request.getOldPassword(), adminSubUserDO.getSalt());
            AssertUtils.equal(oldPassword, adminSubUserDO.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Password error!");

            //覆盖旧盐值，修改密码
            String salt = PasswordEncryptor.generateSalt();
            AdminSubUserQueryParam queryParam = new AdminSubUserQueryParam();
            queryParam.setId(request.getId());
            queryParam.setSalt(salt);
            queryParam.setLoginPassword(PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
            queryParam.setUserType(UserTypeEnum.AGENT_OPERATOR.getCode());
            return adminSubUserRepository.updateAdminSubUserPassword(queryParam);
        } else return false;
    }


    /**
     * 更新或者插入
     *
     * @param request
     * @return
     */
    public Boolean updateWithdrawConfig(AdminWithdrawConfigRequestVO request) {
        // 最小最大金额校验
        BigDecimal minAmountLimit = request.getMinAmountLimit();
        BigDecimal maxAmountLimit = request.getMaxAmountLimit();
        if (Objects.nonNull(minAmountLimit) || Objects.nonNull(maxAmountLimit)) {
            AssertUtils.isTrue(Objects.nonNull(minAmountLimit) && Objects.nonNull(maxAmountLimit)
                    && minAmountLimit.compareTo(maxAmountLimit) < 0, IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }

        AdminWithdrawConfigDO updateDO = new AdminWithdrawConfigDO();
        BeanUtils.copyProperties(request, updateDO);
        updateDO.setAdminUserId(AdminServletUtils.getUserLogin().getAdminUserId());
        updateDO.setVerifyUserName(AdminServletUtils.getUserLogin().getUserName());

        AdminWithdrawConfigDO oldConfigDO = adminWithdrawConfigRepository.getOneByAdminUserId(updateDO.getAdminUserId());
        if (Objects.nonNull(oldConfigDO)) {
            updateDO.setId(oldConfigDO.getId());
            return adminWithdrawConfigRepository.updateById(updateDO);
        }

        // 如果是插入，则要校验更多参数
        if (BooleanUtils.toBoolean(request.getTrcEnable())) {
            AssertUtils.notBlank(request.getTrcAddr(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }
        if (BooleanUtils.toBoolean(request.getErcEnable())) {
            AssertUtils.notBlank(request.getErcAddr(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }

        if (null == request.getNoAuditAmount()) {
            request.setNoAuditAmount(BigDecimal.ZERO);
        }

        AssertUtils.isTrue(Objects.nonNull(minAmountLimit) && Objects.nonNull(maxAmountLimit)
                && minAmountLimit.compareTo(maxAmountLimit) < 0, IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getDayTimesLimit(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getNoAuditAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getFeeTypeChangeThreshold(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getFeeFix(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getFeeRelative(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        return adminWithdrawConfigRepository.saveOrUpdate(updateDO);
    }

    public AdminWithdrawConfigResVO getWithdrawConfigDetail(Long adminUserId) {
        AdminWithdrawConfigDO configDO = adminWithdrawConfigRepository.getOneByAdminUserId(adminUserId);
        if (Objects.isNull(configDO)) {
            return new AdminWithdrawConfigResVO();
        }

        AdminWithdrawConfigResVO result = new AdminWithdrawConfigResVO();
        BeanUtils.copyProperties(configDO, result);
        return result;
    }

    public Boolean updateChargeConfig(AdminChargeConfigRequestVO request) {
        Long adminUserId = AdminServletUtils.getUserLogin().getAdminUserId();
        // 最小最大金额校验
        BigDecimal minAmountLimit = request.getMinAmountLimit();
        BigDecimal maxAmountLimit = request.getMaxAmountLimit();
        if (Objects.nonNull(minAmountLimit) || Objects.nonNull(maxAmountLimit)) {
            AssertUtils.isTrue(Objects.nonNull(minAmountLimit) && Objects.nonNull(maxAmountLimit)
                    && minAmountLimit.compareTo(maxAmountLimit) < 0, IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }

        AdminChargeConfigDO updateDO = new AdminChargeConfigDO();
        BeanUtils.copyProperties(request, updateDO);
        updateDO.setAdminUserId(adminUserId);
        updateDO.setVerifyUserName(AdminServletUtils.getUserLogin().getUserName());

        AdminChargeConfigDO oldConfigDO = adminChargeConfigRepository.getOneByAdminUserId(adminUserId);
        if (Objects.nonNull(oldConfigDO)) {
            updateDO.setId(oldConfigDO.getId());
            return adminChargeConfigRepository.updateById(updateDO);
        }

        return adminChargeConfigRepository.save(updateDO);
    }

    public AdminChargeConfigResVO getChargeConfigDetail(Long adminUserId) {
        AdminChargeConfigDO configDO = adminChargeConfigRepository.getOneByAdminUserId(adminUserId);
        if (Objects.isNull(configDO)) {
            return new AdminChargeConfigResVO();
        }
        AdminChargeConfigResVO result = new AdminChargeConfigResVO();
        BeanUtils.copyProperties(configDO, result);
        return result;
    }

    public Boolean batchGather(AdminTokenDTO tokenDTO, List<AdminGatherBatchRequestVO> request) {
        if (CollectionUtils.isEmpty(request)) {
            return true;
        }

        Map<Long, Integer> param = request.stream().collect(
                Collectors.toMap(AdminGatherBatchRequestVO::getUserId, AdminGatherBatchRequestVO::getProtocol));
        // 简单权限拦一道
        Long adminUserId = UserTypeEnum.AGENT.equals(tokenDTO.getUserType()) ? tokenDTO.getId() : tokenDTO.getAdminUserId();
        List<AppUserDO> appUserDOS = appUserRepository.listByIds(param.keySet());
        List<Long> userIds = appUserDOS.stream().filter(o -> o.getAdminUserId().equals(adminUserId))
                .map(AppUserDO::getId).collect(Collectors.toList());

        for (Long userId : userIds) {
            chainGatherService.doGather(userId, ProtocolTypeEnum.byCode(param.get(userId)));
        }

        return true;
    }

    @Transactional(rollbackFor = Throwable.class)
    public Boolean createHoldemTable(AdminHoldemTableRequestVO request) {
        TableRuleDO tableRuleDO = doCreateHoldemTableRule(request);
        TableDO tableDO = doCreateHoldemTable(request, tableRuleDO);

        return tableDO.getId() > 0;
    }

    private TableRuleDO doCreateHoldemTableRule(AdminHoldemTableRequestVO request) {
        // 先捞出holdem规则模板
        HoldemTableRuleTemplateDO templateDO = holdemTableRuleTemplateRepository.getById(request.getRuleTemplateId());
        AssertUtils.notNull(templateDO, IResponseStatusMsg.APIEnum.PARAM_ERROR, "规则模板不存在");

        // 不需校验大盲、小盲、最小、最大加注，能存入templateDO
        HoldemTableRuleBO holdemTableRuleBO = new HoldemTableRuleBO();
        BeanUtils.copyProperties(templateDO, holdemTableRuleBO);
        holdemTableRuleBO.setAnte(request.getAnte());

        TableRuleDO tableRuleDO = new TableRuleDO();
        tableRuleDO.setRoomType(RoomType.HOLDEM_NORMAL.getCode());
        tableRuleDO.setWalletType(templateDO.getWalletType());
        tableRuleDO.setTableScale(templateDO.getTableScale());
        tableRuleDO.setMinBuyInAmount(templateDO.getMinBuyInAmount());
        tableRuleDO.setMaxBuyInAmount(templateDO.getMaxBuyInAmount());
        tableRuleDO.setBizValue(JacksonUtils.toJsonString(holdemTableRuleBO));
        tableRuleDO.setDividendRate(templateDO.getDividendRate());
        tableRuleDO.setMaxDividendAmount(templateDO.getMaxDividendAmount());
        tableRuleDO.setBetLimitTime(request.getBetLimitTime());

        // 最大人数限制
        tableRuleDO.setTablePlayerNumLimit(request.getTablePlayerNumLimit());
        if (Objects.isNull(request.getTablePlayerNumLimit()) || request.getTablePlayerNumLimit() < 2 || request.getTablePlayerNumLimit() > 8) {
            tableRuleDO.setTablePlayerNumLimit(8);
        }

        // 先默认为0
        tableRuleDO.setWeight(0);
        tableRuleDO.setAdminUserId(AdminServletUtils.getUserLogin().getAdminUserId());


        // 保存并返回
        tableRuleRepository.save(tableRuleDO);
        return tableRuleDO;
    }

    public TableDO doCreateHoldemTable(AdminHoldemTableRequestVO request, TableRuleDO tableRuleDO) {
        TableDO tableDO = new TableDO();
        Long adminUserId = AdminServletUtils.getUserLogin().getAdminUserId();
        tableDO.setRoomType(tableRuleDO.getRoomType());
        tableDO.setWalletType(tableRuleDO.getWalletType());
        tableDO.setTableNo(tableHelper.nextTableNo(adminUserId, tableDO.getRoomType()));
        tableDO.setAdminUserId(adminUserId);

        // 默认为0，后面代码自增
        tableDO.setGameRound(0);
        tableDO.setIsSelfDefinition(0);
        tableDO.setPassword(null);
        tableDO.setOwnerUserId(null);

        // 规则相关
        tableDO.setTableRuleId(tableRuleDO.getId());
        tableDO.setCurPlayerNum(0);
        // 最大人数限制
        tableDO.setTablePlayerNumLimit(request.getTablePlayerNumLimit());
        if (Objects.isNull(request.getTablePlayerNumLimit()) || request.getTablePlayerNumLimit() < 2 || request.getTablePlayerNumLimit() > 8) {
            tableDO.setTablePlayerNumLimit(8);
        }

        // 状态
        tableDO.setStatus(TableStatus.OPEN.getCode());

        // 庄家、大小盲位置
        HoldemTableBO holdemTableBO = new HoldemTableBO();
        // 先捞出holdem规则模板
        HoldemTableRuleTemplateDO templateDO = holdemTableRuleTemplateRepository.getById(request.getRuleTemplateId());
        AssertUtils.notNull(templateDO, IResponseStatusMsg.APIEnum.PARAM_ERROR, "规则模板不存在");
        holdemTableBO.setTableType(templateDO.getTableType());
        holdemTableBO.setDealerPosition(1);
        holdemTableBO.setSmallBlindPosition(2);
        holdemTableBO.setBigBlindPosition(3);
        holdemTableBO.setTableScale(templateDO.getTableScale());
        tableDO.setBizValue(JacksonUtils.toJsonString(holdemTableBO));

        // 保存并返回
        tableRepository.save(tableDO);
        return tableDO;
    }

    public Boolean switchMemberStatus(AdminTokenDTO userLogin, Long userId) {
        AppUserDO oldUserDO = appUserRepository.getById(userId);
        AssertUtils.equal(userLogin.getAdminUserId(), oldUserDO.getAdminUserId(), IResponseStatusMsg.APIEnum.ACCOUNT_AUTH_FAIL);

        Integer newStatus = BooleanUtils.toInteger(!BooleanUtils.toBoolean(oldUserDO.getStatus()));
        AppUserDO updateDO = new AppUserDO();
        updateDO.setId(oldUserDO.getId());
        updateDO.setStatus(newStatus);

        return appUserRepository.updateById(updateDO);
    }

    public List<AdminGatherConfigResVO> gatherConfigDetail(AdminTokenDTO userLogin) {
        List<ChainGatherWalletDO> gatherWalletDOS = chainGatherWalletRepository.listByAdminUserId(userLogin.getAdminUserId());
        return gatherWalletDOS.stream().map(o -> {
            AdminGatherConfigResVO vo = new AdminGatherConfigResVO();
            BeanUtils.copyProperties(o, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 没有就保存，有就更新
     *
     * @param userLogin
     * @param request
     * @return
     */
    @Transactional(rollbackFor = Throwable.class)
    public Boolean updateGatherConfig(AdminTokenDTO userLogin, List<AdminGatherConfigRequestVO> request) {
        for (AdminGatherConfigRequestVO requestVO : request) {
            AssertUtils.notNull(requestVO.getProtocol(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "协议不能为空");
            ChainGatherWalletDO walletDO = chainGatherWalletRepository.getById(requestVO.getId());
            if (Objects.isNull(walletDO)) {
                // 新增参数校验
                AssertUtils.notBlank(requestVO.getPrivateKey(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "私钥不能为空");
                AssertUtils.notNull(requestVO.getGatherThreshold(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "阈值不能为空");
                AssertUtils.notNull(requestVO.getAutoGather(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "是否自动归集不能为空");
                requestVO.setAmount(BigDecimal.ZERO);
                requestVO.setAdminUserId(userLogin.getId());
                chainGatherWalletRepository.save(requestVO);
                continue;
            }
            AssertUtils.equal(walletDO.getAdminUserId(), userLogin.getId(), IResponseStatusMsg.APIEnum.ACCOUNT_AUTH_FAIL);
            chainGatherWalletRepository.updateById(requestVO);
        }
        return true;
    }

    public void setCustomConfig(Long adminUserId, AdminCustomRequestVO requestVO) {
        userConfigService.setString(adminUserId, UserConfigType.CUSTOM_TG_ACCOUNT, requestVO.getTgAccount());
    }

    public AdminCustomResVO getCustomConfig(Long adminUserId) {
        String result = userConfigService.getString(adminUserId, UserConfigType.CUSTOM_TG_ACCOUNT);
        AdminCustomResVO resVO = new AdminCustomResVO();
        resVO.setTgAccount(result);
        return resVO;
    }
}
