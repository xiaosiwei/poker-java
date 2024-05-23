package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.util.List;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildDetailResVO", description = "公会详细信息")
public class GuildDetailResVO extends GuildListResVO {

    @ApiModelProperty("公会成员列表")
    private List<GuildMemberInfoVO> memberList;

    public GuildDetailResVO(GuildListResVO resVO, List<GuildMemberInfoVO> memberList) {
        BeanUtils.copyProperties(resVO, this);
        this.memberList = memberList;
    }
}
