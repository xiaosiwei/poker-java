package com.nt.model.dto;

import com.nt.common.enums.TransactionTypeEnum;
import lombok.Data;


@Data
public class GetBlockTransactionDTO {

    private TransactionTypeEnum transactionType;

    private String blockHash;

    private String blockNumber;

    private String from;

    private String gas;

    private String gasPrice;

    private String hash;

    private String input;

    private String nonce;

    private String to;

    private String transactionIndex;

    private String value;

    private String type;

    private String v;

    private String r;

    private String s;

    //查询交易详情来获取
    private Integer transStatus;

}
