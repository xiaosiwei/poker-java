package com.nt.model.res;

import com.nt.repository.manage.domain.AppNoticeDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/6/11
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "HomeResVO", description = "首页内容")
public class HomeResVO {

    @ApiModelProperty("顶部公告列表")
    private List<AppNoticeDO> noticeList;


    @ApiModelProperty("房间列表")
    private List<GameInfoVO> roomList;

}
