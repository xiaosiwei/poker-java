package com.nt.model.dto;

import lombok.Data;

import java.util.Map;


@Data
public class TronEventLogDTO {

    private Long block_number;

    private Long block_timestamp;

    private String caller_contract_address;

    private String contract_address;

    private Integer event_index;

    private String event_name;

    private String event;

    private String transaction_id;

    private Boolean _unconfirmed;

    private Map<String, String> result;

    private Map<String, String> result_type;

}
