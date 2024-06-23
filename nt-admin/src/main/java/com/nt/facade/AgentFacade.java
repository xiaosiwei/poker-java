package com.nt.facade;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.req.admin.AdminChargeConfigRequestVO;
import com.nt.model.req.admin.AdminGatherBatchRequestVO;
import com.nt.model.req.admin.AdminWithdrawConfigRequestVO;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
import com.nt.model.res.admin.AdminChargeConfigResVO;
import com.nt.model.res.admin.AdminWithdrawConfigResVO;
import com.nt.repository.admin.AdminChargeConfigRepository;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminWithdrawConfigRepository;
import com.nt.repository.admin.domain.*;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.ChainGatherService;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.PasswordEncryptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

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

        return adminSubUserRepository.save(adminSubUserDO);
    }


    /**
     * 更新或者插入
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
        updateDO.setVerifyUserName(AdminServletUtils.getUserLogin().getUserName());

        AdminWithdrawConfigDO oldConfigDO = adminWithdrawConfigRepository.getOneByAdminUserId(request.getAdminUserId());
        if (Objects.nonNull(oldConfigDO)) {
            updateDO.setId(oldConfigDO.getId());
        } else {
            // 如果是插入，则要校验更多参数
            if (BooleanUtils.toBoolean(request.getTrcEnable())) {
                AssertUtils.notBlank(request.getTrcAddr(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            }
            if (BooleanUtils.toBoolean(request.getErcEnable())) {
                AssertUtils.notBlank(request.getErcAddr(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            }
            AssertUtils.isTrue(Objects.nonNull(minAmountLimit) && Objects.nonNull(maxAmountLimit)
                    && minAmountLimit.compareTo(maxAmountLimit) < 0, IResponseStatusMsg.APIEnum.PARAM_ERROR);
            AssertUtils.notNull(request.getDayTimesLimit(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            AssertUtils.notNull(request.getNoAuditAmount(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            AssertUtils.notNull(request.getFeeTypeChangeThreshold(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            AssertUtils.notNull(request.getFeeFix(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
            AssertUtils.notNull(request.getFeeRelative(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }

        return adminWithdrawConfigRepository.saveOrUpdate(updateDO);
    }

    public AdminWithdrawConfigResVO getWithdrawConfigDetail(Long adminUserId) {
        AdminWithdrawConfigDO configDO = adminWithdrawConfigRepository.getOneByAdminUserId(adminUserId);
        AdminWithdrawConfigResVO result = new AdminWithdrawConfigResVO();
        BeanUtils.copyProperties(configDO, result);
        return result;
    }

    public Boolean updateChargeConfig(AdminChargeConfigRequestVO request) {
        // 最小最大金额校验
        BigDecimal minAmountLimit = request.getMinAmountLimit();
        BigDecimal maxAmountLimit = request.getMaxAmountLimit();
        if (Objects.nonNull(minAmountLimit) || Objects.nonNull(maxAmountLimit)) {
            AssertUtils.isTrue(Objects.nonNull(minAmountLimit) && Objects.nonNull(maxAmountLimit)
                    && minAmountLimit.compareTo(maxAmountLimit) < 0, IResponseStatusMsg.APIEnum.PARAM_ERROR);
        }

        AdminChargeConfigDO updateDO = new AdminChargeConfigDO();
        BeanUtils.copyProperties(request, updateDO);
        updateDO.setVerifyUserName(AdminServletUtils.getUserLogin().getUserName());

        AdminChargeConfigDO oldConfigDO = adminChargeConfigRepository.getOneByAdminUserId(request.getAdminUserId());
        if (Objects.nonNull(oldConfigDO)) {
            updateDO.setId(oldConfigDO.getId());
        }

        return adminChargeConfigRepository.saveOrUpdate(updateDO);
    }

    public AdminChargeConfigResVO getChargeConfigDetail(Long adminUserId) {
        AdminChargeConfigDO configDO = adminChargeConfigRepository.getOneByAdminUserId(adminUserId);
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
}
