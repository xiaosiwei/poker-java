package com.nt.model.req.admin;

import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.domain.AppNoticeDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminUserUpdatePasswordRequestVO", description = "后台用户修改密码请求实体")
public class AdminUserUpdatePasswordRequestVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "旧密码")
    private String OldPassword;

    @ApiModelProperty(value = "新密码")
    private String newPassword;
}
