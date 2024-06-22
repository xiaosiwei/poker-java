package com.nt.repository.chain.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_chain_event_log")
public class ChainEventLogDO extends BaseDO {

    private String transactionHash;

    private String eventType;

    /**
     * 内容：最多512字符
     */
    private String content;

    /**
     * 协议
     */
    private Integer protocol;

    /**
     * 状态：0=待处理，1=处理成功, 2=处理失败
     */
    private Integer status;

}
