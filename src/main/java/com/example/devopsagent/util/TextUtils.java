package com.example.devopsagent.util;

import java.math.BigDecimal;
import java.util.Map;

public class TextUtils {
    public static boolean hasText(String s) {
        return s != null && s.trim().length() > 0;
    }
    public static String lower(String s) {
        return s == null ? "" : s.toLowerCase();
    }
    public static double number(Map<String, Object> map, String key, double defaultValue) {
        if (map == null || !map.containsKey(key) || map.get(key) == null) return defaultValue;
        Object v = map.get(key);
        if (v instanceof Number) return ((Number) v).doubleValue();
        if (v instanceof BigDecimal) return ((BigDecimal) v).doubleValue();
        try { return Double.parseDouble(String.valueOf(v)); } catch (Exception e) { return defaultValue; }
    }
}
