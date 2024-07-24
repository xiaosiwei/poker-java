package com.nt.common.response;

import com.nt.common.constants.AppConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "后端响应基类,所有接口的响应接口都会封装到该对象的data字段中!")
public class RespModel {

    @ApiModelProperty(value = "业务状态码：200=成功，500=系统异常，其他业务错误码待补充")
    private Integer code;

    @ApiModelProperty(value = "请求是否成功")
    private Boolean success;

    @ApiModelProperty(value = "描述信息")
    private String description;

    @ApiModelProperty(value = "业务数据")
    private Object data;

    @ApiModelProperty(value = "请求ID")
    private String requestId;

    public static RespModel error(String desc) {
        return error(AppConstant.UNKNOW_ERROR_CODE, desc);
    }

    public static RespModel error(Integer code, Object data) {
        return build(code, Boolean.FALSE, AppConstant.ERROR_MESSAGE, data);
    }

    public static RespModel success(Object data) {
        return build(AppConstant.SUCCESS_CODE, Boolean.TRUE, AppConstant.SUCCESS_MESS, data);
    }

    private static RespModel build(Integer code, Boolean success, String message, Object data) {
        RespModel model = new RespModel();
        model.setCode(code);
        model.setSuccess(success);
        model.setDescription(message);
        model.setData(data);
        return model;
    }


}
