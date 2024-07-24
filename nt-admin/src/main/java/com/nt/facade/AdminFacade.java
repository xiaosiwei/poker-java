package com.nt.facade;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.UserStatusEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.game.holdem.TableType;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.query.AdminSubUserQueryParam;
import com.nt.model.query.AdminUserQueryParam;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.*;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AdminDirectDividendRateResVO;
import com.nt.model.res.admin.AdminUserListResVO;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.game.HoldemTableRuleTemplateRepository;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppConfigService;
import com.nt.service.AppTelegramBotService;
import com.nt.service.AppUserService;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PasswordEncryptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class AdminFacade {
    @Resource
    private AppTelegramBotService appTelegramBotService;
    @Resource
    private AppUserService appUserService;
    @Resource
    private AdminUserRepository adminUserRepository;
    @Resource
    private AdminSubUserRepository adminSubUserRepository;
    @Resource
    private LoginLogoutFacade loginLogoutFacade;
    @Resource
    private HoldemTableRuleTemplateRepository holdemTableRuleTemplateRepository;

    @Resource
    private AppConfigService appConfigService;

    @Transactional(rollbackFor = Throwable.class)
    public Boolean createAgent(CreateAgentRequestVO request) {
        AssertUtils.notNull(request.getTelegramUserId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        loginLogoutFacade.validateUsernameDuplicate(request.getUserName());

        // 创建普通用户，用于记录钱包信息
        AppUserDO appUserDO = appUserService.createAdminUser(-1L, UserTypeEnum.AGENT, request.getTelegramUserId(), request.getName());

        // 创建agentUser信息
        AdminUserDO adminUserDO = new AdminUserDO();
        adminUserDO.setAppUserId(appUserDO.getId());
        adminUserDO.setUserName(request.getUserName());
        adminUserDO.setSalt(PasswordEncryptor.generateSalt());
        adminUserDO.setLoginPassword(PasswordEncryptor.hashPassword(request.getLoginPassword(), adminUserDO.getSalt()));
        adminUserDO.setStatus(UserStatusEnum.NORMAL.getCode());
        adminUserDO.setUserType(UserTypeEnum.AGENT.getCode());
        adminUserDO.setDividendRate(request.getDividendRate());
        adminUserDO.setTelegramUserId(request.getTelegramUserId());
        adminUserDO.setCreateTime(LocalDateTime.now());

        adminUserDO.setName(request.getName());
        adminUserDO.setAdminUserId(-1L);
        adminUserRepository.save(adminUserDO);

        // 创建tgbot相关信息
        AppTelegramBotDO botDO = appTelegramBotService.addBot(adminUserDO.getId(), appUserDO.getId(), request.getTgBotName(),
                request.getTgBotUserName(), request.getTgBotToken());
        return botDO != null;
    }
    public PageResponseVO<AdminUserListResVO> getOperatorList(PageRequestVO<AdminUserListRequestVO> request,UserTypeEnum userType){
        pageParamValidate(request);
        AdminUserListRequestVO param = request.getParam();
        AdminSubUserQueryParam queryParam = new AdminSubUserQueryParam();
        queryParam.setUserType(userType.getCode());
        queryParam.setUserName(param.getUserName());
        queryParam.setName(null);
        queryParam.setStatus(param.getStatus());
        IPage<AdminSubUserDO> adminSubUserDOPage = adminSubUserRepository.pageByParam(queryParam,request.getPage(), request.getPageSize());
        List<AdminSubUserDO> adminUserDOList = adminSubUserDOPage.getRecords();
        PageResponseVO<AdminUserListResVO> result=new PageResponseVO<>();
        if(adminUserDOList.isEmpty()){
            return result;
        }

        List<AdminUserListResVO> resVOList = Lists.newArrayList();
        for (AdminSubUserDO adminSubUserDO : adminUserDOList) {
            AdminUserListResVO resVO = new AdminUserListResVO();
            BeanUtils.copyProperties(adminSubUserDO, resVO);
            resVOList.add(resVO);
        }

        result.setTotal(adminSubUserDOPage.getTotal());
        result.setRecords(resVOList);
        return result;
    }

    public Boolean updateOperator(AdminUserUpdateRequestVO request,UserTypeEnum userType){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notBlank(request.getName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Name mustn't be blank!");
        AdminSubUserQueryParam queryParam = new AdminSubUserQueryParam();
        queryParam.setId(request.getId());
        queryParam.setName(request.getName());
        queryParam.setUserType(userType.getCode());

        return adminSubUserRepository.updateOperator(queryParam);
    }

    public boolean updateOperatorStatus(AdminUserUpdateRequestVO request){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        return  adminSubUserRepository.updateStatus(request.getId(),request.getStatus()==0?1:0,request.getStatus());
    }

    public boolean updateOperatorPassword(AdminUserUpdatePasswordRequestVO request,UserTypeEnum userType){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notBlank(request.getNewPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "NewPassword mustn't be blank!");
        String salt=PasswordEncryptor.generateSalt();

        AdminSubUserQueryParam queryParam=new AdminSubUserQueryParam();
        queryParam.setId(request.getId());
        queryParam.setSalt(salt);
        queryParam.setLoginPassword(PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
        queryParam.setUserType(userType.getCode());

        return  adminSubUserRepository.updateAdminSubUserPassword(queryParam);
    }

    public boolean updateAdminUserPassword(AdminTokenDTO tokenDTO, AdminUserUpdatePasswordRequestVO request){
        AssertUtils.notNull(request.getOldPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getNewPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        if(Objects.equals(tokenDTO.getUserType(), UserTypeEnum.MANAGER.getCode())){
            AdminUserDO adminUserDO=adminUserRepository.getByUserName(tokenDTO.getUserName());
            AssertUtils.notNull(adminUserDO, IResponseStatusMsg.APIEnum.PARAM_ERROR);

            String oldPassword=PasswordEncryptor.hashPassword(request.getOldPassword(), adminUserDO.getSalt());
            AssertUtils.equal(oldPassword,adminUserDO.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Password error!");

            //覆盖旧盐值，修改密码
            String salt=PasswordEncryptor.generateSalt();

            AdminUserQueryParam queryParam=new AdminUserQueryParam();
            queryParam.setId(request.getId());
            queryParam.setSalt(salt);
            queryParam.setLoginPassword(PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
            queryParam.setUserType(UserTypeEnum.MANAGER.getCode());

            return adminUserRepository.updateAdminUserPassword(queryParam);
        } else if (Objects.equals(tokenDTO.getUserType(), UserTypeEnum.MANAGER_OPERATOR.getCode())) {
            AdminSubUserDO adminSubUserDO=adminSubUserRepository.getByUserName(tokenDTO.getUserName());
            AssertUtils.notNull(adminSubUserDO, IResponseStatusMsg.APIEnum.PARAM_ERROR);

            String oldPassword=PasswordEncryptor.hashPassword(request.getOldPassword(), adminSubUserDO.getSalt());
            AssertUtils.equal(oldPassword,adminSubUserDO.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Password error!");

            //覆盖旧盐值，修改密码
            String salt=PasswordEncryptor.generateSalt();
            AdminSubUserQueryParam queryParam=new AdminSubUserQueryParam();
            queryParam.setId(request.getId());
            queryParam.setSalt(salt);
            queryParam.setLoginPassword(PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
            queryParam.setUserType(UserTypeEnum.MANAGER_OPERATOR.getCode());
            return adminSubUserRepository.updateAdminSubUserPassword(queryParam);
        }
       else return false;
    }

    @Transactional(rollbackFor = Throwable.class)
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
        adminSubUserDO.setUserType(UserTypeEnum.MANAGER_OPERATOR.getCode());
        adminSubUserDO.setCreateTime(LocalDateTime.now());

        return adminSubUserRepository.save(adminSubUserDO);
    }

    public Boolean createHoldemTableRuleTemplate(AdminHoldemTableRuleTemplateRequestVO request) {
        // 校验几个参数 (就不另起函数了)
        HoldemTableRuleTemplateDO templateDO = new HoldemTableRuleTemplateDO();
        BeanUtils.copyProperties(request, templateDO);
        templateDO.setAdminUserId(-1L);

        // 参数判断
        holdemTableRuleTemplateParamValidate(request);

        // 如果是快速场，只能有一种规模的
        if (TableType.TURBO_DOLLAR.equals(request.getTableType())) {

            List<HoldemTableRuleTemplateDO> oldTurboDOs = holdemTableRuleTemplateRepository.listByTableTypeAndScale(
                    request.getTableType(), request.getTableScale());
            AssertUtils.notEmpty(oldTurboDOs, IResponseStatusMsg.APIEnum.STATUS_ERROR, "快速场每种规模只能有一个模板");
        }

        // 直接使用Map
        Map<Integer, BigDecimal> maxDividendMap = Maps.newHashMap();
        for (Integer i = 0;i < 2;i++) {
            maxDividendMap.put(i, BigDecimal.ZERO);
        }
        for (Integer i = 2;i <= 4;i++) {
            maxDividendMap.put(i, request.getMaxDividendAmount24());
        }
        for (Integer i = 5;i <= 8;i++) {
            maxDividendMap.put(i, request.getMaxDividendAmount58());
        }
        templateDO.setMaxDividendAmount(JacksonUtils.toJsonString(maxDividendMap));
        return holdemTableRuleTemplateRepository.save(templateDO);
    }

    @Transactional
    public Boolean updateHoldemTableRuleTemplate(AdminHoldemTableRuleTemplateRequestVO request) {
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        HoldemTableRuleTemplateDO oldTemplateDO = holdemTableRuleTemplateRepository.getById(request.getId());
        Map<Integer, BigDecimal> maxDividendMap = JacksonUtils.parseMap(oldTemplateDO.getMaxDividendAmount(), Integer.class, BigDecimal.class);
        if (Objects.nonNull(request.getMaxDividendAmount24())) {
            for (Integer i = 2;i <= 4;i++) {
                maxDividendMap.put(i, request.getMaxDividendAmount24());
            }
        }
        if (Objects.nonNull(request.getMaxDividendAmount58())) {
            for (Integer i = 5;i <= 8;i++) {
                maxDividendMap.put(i, request.getMaxDividendAmount58());
            }
        }
        HoldemTableRuleTemplateDO updateTemplateDO = new HoldemTableRuleTemplateDO();
        BeanUtils.copyProperties(request, updateTemplateDO);
        updateTemplateDO.setMaxDividendAmount(JacksonUtils.toJsonString(maxDividendMap));
        Boolean result = holdemTableRuleTemplateRepository.updateById(updateTemplateDO);

        // 再捞出来，并构造请求参数进行参数校验
        AdminHoldemTableRuleTemplateRequestVO validRequest = new AdminHoldemTableRuleTemplateRequestVO();
        HoldemTableRuleTemplateDO newTemplateDO = holdemTableRuleTemplateRepository.getById(updateTemplateDO.getId());
        BeanUtils.copyProperties(newTemplateDO, validRequest);
        // TODO: 先这样吧，后面再改
        maxDividendMap = JacksonUtils.parseMap(newTemplateDO.getMaxDividendAmount(), Integer.class, BigDecimal.class);
        validRequest.setMaxDividendAmount24(maxDividendMap.get(2));
        validRequest.setMaxDividendAmount58(maxDividendMap.get(5));
        holdemTableRuleTemplateParamValidate(validRequest);

        return result;
    }
    private void pageParamValidate(PageRequestVO<?> request) {
        AssertUtils.isTrue(Objects.nonNull(request.getPage())
                && Objects.nonNull(request.getPageSize()), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.isTrue(request.getPageSize() <= 50, IResponseStatusMsg.APIEnum.PARAM_ERROR);
    }

    private void holdemTableRuleTemplateParamValidate(AdminHoldemTableRuleTemplateRequestVO request) {
        AssertUtils.notNull(request.getTableType(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "桌子类型不能为空");
        AssertUtils.notNull(request.getTableScale(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "桌子规模不能为空");
        AssertUtils.notNull(request.getWalletType(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "币种类型不能为空");
        AssertUtils.notNull(request.getSmallBlindAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "小盲不能为空");
        AssertUtils.isTrue(request.getSmallBlindAmount().compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "小盲不能为负数");
        AssertUtils.notNull(request.getBigBlindAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "大盲不能为空");
        AssertUtils.isTrue(request.getBigBlindAmount().compareTo(request.getSmallBlindAmount().multiply(BigDecimal.valueOf(2))) >= 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "大盲注额必须大于等于2倍小盲注额");
        // 如果枪口金额存在，则必须大于2倍大盲
        if (Objects.nonNull(request.getGunAmount())) {
            AssertUtils.isTrue(request.getGunAmount().compareTo(request.getBigBlindAmount().multiply(BigDecimal.valueOf(2))) >= 0,
                    IResponseStatusMsg.APIEnum.PARAM_ERROR, "枪口注额必须大于等于2倍大盲注额");
        }
        AssertUtils.notNull(request.getMinRaiseAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "最小加注不能为空");
        AssertUtils.isTrue(request.getMinRaiseAmount().compareTo(request.getBigBlindAmount()) >= 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "最小加注必须大于等于大盲注额");
        AssertUtils.notNull(request.getMaxRaiseAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "最大加注不能为空");
        AssertUtils.isTrue(request.getMaxRaiseAmount().compareTo(request.getMinRaiseAmount()) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "最大加注必须大于最小加注");
        AssertUtils.notNull(request.getMinBuyInAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "最小带入不能为空");
        AssertUtils.isTrue(request.getMinBuyInAmount().compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "最小带入必须大于0");
        AssertUtils.notNull(request.getMaxBuyInAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "最大带入不能为空");
        AssertUtils.isTrue(request.getMaxBuyInAmount().compareTo(request.getMinBuyInAmount()) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "最大加注必须大于最小加注");
        AssertUtils.notNull(request.getDividendRate(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "抽水比例不能为空");
        AssertUtils.isTrue(request.getDividendRate().compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "抽水比例必须大于0");
        AssertUtils.notNull(request.getMaxDividendAmount24(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "2-4人抽水上限不能为空");
        AssertUtils.isTrue(request.getMaxDividendAmount24().compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "抽水上限必须大于0");
        AssertUtils.notNull(request.getMaxDividendAmount58(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "5-8人抽水上限不能为空");
        AssertUtils.isTrue(request.getMaxDividendAmount58().compareTo(BigDecimal.ZERO) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "抽水上限必须大于0");
        AssertUtils.isTrue(request.getMaxDividendAmount58().compareTo(request.getMaxDividendAmount24()) > 0,
                IResponseStatusMsg.APIEnum.PARAM_ERROR, "5-8人抽水上限必须大于2-4人抽水上限");

        // 如果是经典局、快速局，则必须要有枪口配置
        if (TableType.CLASSIC_DOLLAR.equalByCode(request.getTableType()) || TableType.TURBO_DOLLAR.equalByCode(request.getTableType())) {
            AssertUtils.isTrue(Objects.nonNull(request.getGunAmount()) && request.getGunAmount().compareTo(BigDecimal.ZERO) > 0,
                    IResponseStatusMsg.APIEnum.PARAM_ERROR, "经典局必须有枪口");
        }

        // 如果是松浪局，不能有枪口
        if (TableType.LAG_DOLLAR.equalByCode(request.getTableType())) {
            AssertUtils.isTrue(Objects.isNull(request.getGunAmount()) || request.getGunAmount().compareTo(BigDecimal.ZERO) == 0,
                    IResponseStatusMsg.APIEnum.PARAM_ERROR, "松浪局不能有枪口");
        }
    }

    public void setDirectDividendRate(AppUserDO userLogin, AdminDirectDividendRateRequestVO requestVO) {
        appConfigService.setBigDecimal(AppConfigType.DIRECT_DIVIDEND_RATE, requestVO.getDividendRate());
    }

    public AdminDirectDividendRateResVO getDirectDividendRate(AppUserDO userLogin) {
        BigDecimal value = appConfigService.getBigDecimal(AppConfigType.DIRECT_DIVIDEND_RATE);
        AdminDirectDividendRateResVO resVO = new AdminDirectDividendRateResVO();
        resVO.setDividendRate(value);
        return resVO;
    }
}
