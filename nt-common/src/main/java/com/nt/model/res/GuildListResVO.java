package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildListResVO", description = "公会列表信息")
public class GuildListResVO {

    @ApiModelProperty("公会ID")
    private Long id;

    @ApiModelProperty("公会名称")
    private String name;

    @ApiModelProperty("公会编码")
    private String code;

    @ApiModelProperty("公会头像")
    private String avatar;

    @ApiModelProperty("股票数量")
    private Integer stockNum;

    @ApiModelProperty("股票总价值")
    private BigDecimal totalStockPrice;

    @ApiModelProperty("股票单价")
    private BigDecimal stockPrice;

    @ApiModelProperty("公会积分")
    private Long guildScore;

    @ApiModelProperty("成员数量")
    private Integer memberNum;

//    @ApiModelProperty("助力次数")
//    private Integer boostedNum;

    @ApiModelProperty("公会等级")
    private Integer level;

    @ApiModelProperty("会长信息")
    private GuildMemberInfoVO masterInfo;

//    @ApiModelProperty("公会操作条件信息")
//    private GuildOpInfoVO opInfo;

}
