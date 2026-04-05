package edu.itmo.posintegrator.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Mapper {
    public static LocalDateTime parseFlexibleDateTime(String timeStr) {
        if (timeStr.contains("T")) {
            if (timeStr.contains(".")) {
                timeStr = timeStr.substring(0, timeStr.indexOf("."));
            }
            return LocalDateTime.parse(timeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        return LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public static List<Map<String, Object>> getListOfMaps(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value instanceof List<?> list) {
            return (List<Map<String, Object>>) list;
        }
        return Collections.emptyList();
    }

    public static List<String> getListOfStrings(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value instanceof List<?> list) {
            return (List<String>) list;
        }
        return Collections.emptyList();
    }

    public static Map<String, Object> getMap(Map<String, Object> map, String key) {
        Object value = map != null ? map.get(key) : null;
        if (value instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        return Collections.emptyMap();
    }
}
