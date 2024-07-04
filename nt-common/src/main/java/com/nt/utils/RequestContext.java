// All rights reserved
package com.nt.utils;

/**
 * @version 1.0
 * @created 2023/3/3 上午10:26
 **/
public class RequestContext {
    private static final ThreadLocal<Long> requestTime = new ThreadLocal<>();

    public static Long get() {
        return requestTime.get();
    }

    public static void set(long mills) {
        requestTime.set(mills);
    }

    public static void remove(){
        requestTime.remove();
    }

}
