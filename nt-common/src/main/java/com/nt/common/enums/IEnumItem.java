// Copyright (C) 2023 Meituan
// All rights reserved
package com.nt.common.enums;


import com.nt.utils.CompareUtils;

/**
 * @author xiaosiwei
 * @version 1.0
 * @created 2023/3/2 下午3:14
 **/
public interface IEnumItem<K,V> {
    K getCode();
    V getMessage();

    default boolean equalByCode(K code) {
        return CompareUtils.equals(getCode(), code);
    }
}