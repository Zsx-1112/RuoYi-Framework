package com.ruoyi.aiedu.util;

/**
 * Map/聚合查询结果的取值安全转换工具。
 *
 * <p>各服务此前各自维护同名私有方法，本工具以“最宽容”语义为基准：
 * Number 直接取值，非 Number 尝试解析，解析失败按各自默认值返回。
 *
 * @author ruoyi
 */
public final class AiValueUtils {

    private AiValueUtils() {
    }

    /**
     * 安全转为 Long（null 或解析失败返回 null）。
     *
     * @param v 对象
     * @return Long 值
     */
    public static Long toLong(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        try {
            return Long.parseLong(v.toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 安全转为 int（null 或解析失败返回 0）。
     *
     * @param v 对象
     * @return int 值
     */
    public static int toInt(Object v) {
        if (v == null) {
            return 0;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        try {
            return Integer.parseInt(v.toString());
        } catch (Exception ignored) {
            return 0;
        }
    }

    /**
     * 安全转为可空 Double（null 或解析失败返回 null，供 AVG 语义使用）。
     *
     * @param v 对象
     * @return Double 值
     */
    public static Double toDoubleOrNull(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        try {
            return Double.parseDouble(v.toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 安全转为 double（null 或解析失败返回 0）。
     *
     * @param v 对象
     * @return double 值
     */
    public static double toDouble(Object v) {
        Double d = toDoubleOrNull(v);
        return d == null ? 0d : d;
    }
}
