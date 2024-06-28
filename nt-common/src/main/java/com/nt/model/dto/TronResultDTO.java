package com.nt.model.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;


@Data
public class TronResultDTO<T> {

    private boolean success;

    private List<T> data;

    private Meta meta;

    @Data
    public static class Meta {

        private Long at;

        private String fingerprint;

        private Integer page_size;

    }

}
