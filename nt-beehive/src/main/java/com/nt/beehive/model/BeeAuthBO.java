package com.nt.beehive.model;

import io.netty.channel.Channel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeeAuthBO {

    private String token;

    private Channel channel;

    private Long userId;

}
