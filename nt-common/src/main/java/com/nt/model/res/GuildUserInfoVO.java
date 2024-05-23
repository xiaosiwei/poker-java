package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildUserInfoVO", description = "公会操作条件信息")
public class GuildUserInfoVO {

    @ApiModelProperty("用户信息")
    private GuildMemberInfoVO memberInfo;

    @ApiModelProperty("担任会长的公会列表")
    private List<GuildListResVO> masterGuildList;

    @ApiModelProperty("持有股票的公会列表")
    private List<GuildListResVO> joinedGuildList;

}
