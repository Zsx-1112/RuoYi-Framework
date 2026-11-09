package com.ruoyi.aiedu.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.exception.ServiceException;

import java.util.Calendar;
import java.util.Date;

/**
 * AI 教育模块通用工具类。
 */
public final class AiEduUtils {

    private AiEduUtils() {
    }

    /**
     * 安全 trim：null 返回空字符串。
     */
    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * JSON 序列化，失败时抛出 ServiceException。
     */
    public static String writeJson(ObjectMapper objectMapper, Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new ServiceException("数据序列化失败");
        }
    }

    /**
     * 当月第一天 00:00:00。
     */
    public static Date beginOfMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 当月最后一天 23:59:59.999。
     */
    public static Date endOfMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
