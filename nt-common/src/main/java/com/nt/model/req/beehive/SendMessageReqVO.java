package com.nt.model.req.beehive;

import com.nt.common.enums.beehive.MsgTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SendMessageReqVO {

    @ApiModelProperty("消息类型")
    private MsgTypeEnum msgType;

    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("序列号，假设前端已经获取到的序列号为N, 规则为：N >=msgSerialNo 则忽略消息，N < msgSerialNo-1则游戏页面刷新，N=msgSerialNo-1则渲染动画")
    private Long serialNo;

    @ApiModelProperty("消息ID，唯一，做幂等用")
    private Long messageId;

    @ApiModelProperty("消息内容,业务任意对象")
    private Object body;

    @ApiModelProperty("目标用户ID")
    private List<Long> toUserIds;

}
