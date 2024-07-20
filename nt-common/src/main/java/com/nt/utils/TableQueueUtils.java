package com.nt.utils;

import com.nt.model.req.game.QuickJoinParamVO;
import org.apache.commons.lang3.StringUtils;

public class TableQueueUtils {

    public static String buildQueueKey(Integer walletType, Integer tableType, Integer tableScale, Integer playerNumLimit){
        return walletType + "_" + tableType + "_" + tableScale + "_" + playerNumLimit;
    }

    public static QuickJoinParamVO getQueueParam(String joinKey){
        if (StringUtils.isBlank(joinKey)) {
            throw new IllegalArgumentException("joinKey is blank!");
        }

        String[] paramArr = joinKey.split("_");

        if (paramArr.length != 4) {
            throw new IllegalArgumentException("joinKey is invalid!");
        }

        return QuickJoinParamVO.builder()
                .walletType(Integer.parseInt(paramArr[0]))
                .tableType(Integer.parseInt(paramArr[1]))
                .tableScale(Integer.parseInt(paramArr[2]))
                .playerNumLimit(Integer.parseInt(paramArr[3]))
                .build();
    }

}
