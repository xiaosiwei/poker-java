package com.nt.model.query;

import com.nt.repository.admin.domain.AdminSubUserDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "AdminSubUserQueryParam", description = "数据库请求参数")
public class AdminSubUserQueryParam extends AdminSubUserDO {
}
