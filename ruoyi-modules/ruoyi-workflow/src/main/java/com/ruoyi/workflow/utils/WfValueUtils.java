package com.ruoyi.workflow.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.core.type.TypeReference;

/**
 * 流程变量取值工具：把 JSON 反序列化后的松散结构（Map/List/String/scalar）
 * 统一归一为去重后的正整数 ID 列表，供审批人、抄送等配置解析复用。
 *
 * @author ruoyi
 * @since 2026-09-30
 */
public final class WfValueUtils {

    private WfValueUtils() {
    }

    /**
     * 将任意松散值归一为去重、正整数的 Long 列表。
     */
    public static List<Long> objectToLongList(Object raw) {
        if (raw == null) {
            return Collections.emptyList();
        }
        if (raw instanceof Collection<?>) {
            List<Long> out = new ArrayList<>();
            for (Object item : (Collection<?>) raw) {
                Long v = objectToLong(item);
                if (v != null && v > 0) {
                    out.add(v);
                }
            }
            return normalize(out);
        }
        if (raw instanceof String) {
            String s = ((String) raw).trim();
            if (s.isEmpty()) {
                return Collections.emptyList();
            }
            if (s.startsWith("[")) {
                // 交给 Jackson 解析真正的 JSON 数组（嵌套数组、含逗号的字符串元素均正确处理）
                try {
                    List<Object> items = WfJsonUtils.mapper().readValue(s, new TypeReference<List<Object>>() {
                    });
                    List<Long> out = new ArrayList<>();
                    for (Object item : items) {
                        Long v = objectToLong(item);
                        if (v != null && v > 0) {
                            out.add(v);
                        }
                    }
                    return normalize(out);
                } catch (Exception e) {
                    return Collections.emptyList();
                }
            }
            if (s.contains(",")) {
                List<Long> out = new ArrayList<>();
                for (String item : s.split(",")) {
                    Long v = objectToLong(item);
                    if (v != null && v > 0) {
                        out.add(v);
                    }
                }
                return normalize(out);
            }
        }
        Long one = objectToLong(raw);
        if (one == null || one <= 0) {
            return Collections.emptyList();
        }
        return Collections.singletonList(one);
    }

    /**
     * 将单个值转为 Long，无法转换时返回 null。
     */
    public static Long objectToLong(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number) {
            return ((Number) raw).longValue();
        }
        if (raw instanceof String) {
            String s = ((String) raw).trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private static List<Long> normalize(Collection<Long> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> set = new LinkedHashSet<>();
        for (Long v : values) {
            if (v != null && v > 0) {
                set.add(v);
            }
        }
        return new ArrayList<>(set);
    }
}
