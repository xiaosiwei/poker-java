package com.nt.model.dto;

import com.nt.common.enums.TransactionTypeEnum;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class TransactionInputResDTO {

    private TransactionTypeEnum transactionType = TransactionTypeEnum.UNKNOW;

    private String from;

    private String to;

    private String rootHash;

    private BigDecimal transAmount;

}
