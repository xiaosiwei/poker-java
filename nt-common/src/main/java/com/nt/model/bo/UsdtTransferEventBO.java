package com.nt.model.bo;

import com.nt.common.enums.ProtocolTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsdtTransferEventBO extends BaseEventLogBO {

    private String from;

    private String to;

    private BigDecimal amount;

    private Long blockNumber;

    private ProtocolTypeEnum protocolType;
}
