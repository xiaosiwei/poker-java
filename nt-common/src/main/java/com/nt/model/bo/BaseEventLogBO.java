package com.nt.model.bo;

import com.nt.common.enums.ChainEventType;
import com.nt.common.enums.ProtocolTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseEventLogBO {

    private String transactionHash;

    private ChainEventType eventType;

    private ProtocolTypeEnum protocolType;

}
