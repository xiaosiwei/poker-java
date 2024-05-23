package com.nt.model.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;


@Data
public class TronResultDTO<T> {

    private boolean success;

    private List<T> data;

}
