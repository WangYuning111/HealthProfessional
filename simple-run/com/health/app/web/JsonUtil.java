package com.health.app.web;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Minimal JSON serializer/parser for the standalone web server.
 * No external dependencies.
 */
public class JsonUtil {

    public static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof Optional<?> opt) {
            return opt.isPresent() ? toJson(opt.get()) : "null";
        }
        if (value instanceof String s) return escape(s);
        if (value instanceof Number n) return n.toString();
        if (value instanceof Boolean b) return b.toString();
        if (value instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append(escape(String.valueOf(e.getKey()))).append(":").append(toJson(e.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
        if (value instanceof Enum<?> e) {
            return escape(e.name());
        }
        if (value instanceof Collection<?> col) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object o : col) {
                if (!first) sb.append(",");
                sb.append(toJson(o));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        }
        // For model objects (HealthProfessional, Appointment, etc.), convert to Map via reflection
        return toJson(beanToMap(value));
    }

    /** Convert a JavaBean to a Map using getter methods (reflection). */
    private static Map<String, Object> beanToMap(Object obj) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (obj == null) return map;
        // Include fields from the class hierarchy
        Class<?> clazz = obj.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Method m : clazz.getDeclaredMethods()) {
                String name = m.getName();
                if (m.getParameterCount() == 0 && name.startsWith("get") && !name.equals("getClass")) {
                    String key = Character.toLowerCase(name.charAt(3)) + name.substring(4);
                    try {
                        m.setAccessible(true);
                        Object val = m.invoke(obj);
                        // Handle LocalDateTime: convert to ISO string
                        if (val instanceof LocalDateTime ldt) {
                            val = ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                        }
                        map.put(key, val);
                    } catch (Exception ignored) {
                    }
                } else if (m.getParameterCount() == 0 && name.startsWith("is") && !name.equals("isEmpty")) {
                    String key = Character.toLowerCase(name.charAt(2)) + name.substring(3);
                    try {
                        m.setAccessible(true);
                        map.put(key, m.invoke(obj));
                    } catch (Exception ignored) {
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        return map;
    }

    public static String success(Object data) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("success", true);
        map.put("message", "success");
        map.put("data", data);
        return toJson(map);
    }

    public static String success(String message, Object data) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("success", true);
        map.put("message", message);
        map.put("data", data);
        return toJson(map);
    }

    public static String fail(String message) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("success", false);
        map.put("message", message != null ? message : "Unknown error");
        map.put("data", null);
        return toJson(map);
    }

    public static Map<String, Object> parseObject(String json) {
        if (json == null || json.trim().isEmpty()) return new HashMap<>();
        String text = json.trim();
        if (!text.startsWith("{") || !text.endsWith("}")) throw new IllegalArgumentException("Invalid JSON object");
        Map<String, Object> result = new HashMap<>();
        text = text.substring(1, text.length() - 1).trim();
        if (text.isEmpty()) return result;

        List<String> pairs = splitTopLevel(text, ',');
        for (String pair : pairs) {
            List<String> kv = splitTopLevel(pair, ':');
            if (kv.size() != 2) continue;
            String key = parseString(kv.get(0).trim());
            Object val = parseValue(kv.get(1).trim());
            result.put(key, val);
        }
        return result;
    }

    private static Object parseValue(String value) {
        if (value.equals("null")) return null;
        if (value.equals("true")) return true;
        if (value.equals("false")) return false;
        if (value.startsWith("\"") && value.endsWith("\"")) return parseString(value);
        if (value.startsWith("{") && value.endsWith("}")) return parseObject(value);
        if (value.startsWith("[") && value.endsWith("]")) {
            String inner = value.substring(1, value.length() - 1).trim();
            if (inner.isEmpty()) return new ArrayList<>();
            List<String> items = splitTopLevel(inner, ',');
            List<Object> list = new ArrayList<>();
            for (String item : items) list.add(parseValue(item.trim()));
            return list;
        }
        try {
            if (value.contains(".")) return Double.parseDouble(value);
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return value;
        }
    }

    private static String parseString(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value.replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t");
    }

    private static List<String> splitTopLevel(String text, char delimiter) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        boolean inString = false;
        StringBuilder current = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '"') inString = !inString;
            if (!inString) {
                if ((c == '{' || c == '[')) depth++;
                else if ((c == '}' || c == ']')) depth--;
            }
            if (c == delimiter && depth == 0 && !inString) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) parts.add(current.toString());
        return parts;
    }

    public static String escape(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        sb.append("\"");
        return sb.toString();
    }
}
