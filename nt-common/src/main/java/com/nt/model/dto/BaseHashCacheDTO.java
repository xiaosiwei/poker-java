package com.nt.model.dto;

import lombok.Data;


@Data
public class BaseHashCacheDTO {

    private Long expireMills;

    private String data;

    private String key;

    public boolean hasExpired() {
        return expireMills != null
                && !expireMills.equals(-1L)
                && expireMills.compareTo(System.currentTimeMillis()) < 0;
    }
}
