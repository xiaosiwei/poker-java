package com.nt.utils;

public class DistanceCalculator {

    private static final double EARTH_RADIUS = 6371e3; // 地球半径（米）

    /**
     * 计算两个地理坐标之间的距离
     *
     * @param lat1 第一个坐标的纬度
     * @param lon1 第一个坐标的经度
     * @param lat2 第二个坐标的纬度
     * @param lon2 第二个坐标的经度
     * @return 距离（米）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLatRad = Math.toRadians(lat2 - lat1);
        double deltaLonRad = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLonRad / 2) * Math.sin(deltaLonRad / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }
}
