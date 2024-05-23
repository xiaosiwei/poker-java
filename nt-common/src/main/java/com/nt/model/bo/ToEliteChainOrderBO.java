package com.nt.model.bo;

import com.nt.common.enums.EliteLevelType;
import lombok.Data;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Data
public class ToEliteChainOrderBO {

    private EliteLevelType level;

    private String address;

}
