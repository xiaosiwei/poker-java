// Copyright (C) 2023 Meituan
// All rights reserved
package com.nt.common.exception;

/**
 * @author xiaosiwei
 * @version 1.0
 * @created 2023/3/2 下午3:19
 **/
public interface IBizException {
    public Integer getCode();
    public String getMessage();
}
