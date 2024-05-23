package com.nt.model.dto;

import lombok.Data;


@Data
public class GetBlockDTO<T> {

    private String jsonrpc;

    private String id;

    private T result;

}
