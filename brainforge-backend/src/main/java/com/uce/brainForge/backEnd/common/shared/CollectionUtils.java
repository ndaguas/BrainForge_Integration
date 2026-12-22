package com.uce.brainForge.backEnd.common.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Null-safe collection copy utilities for JSONB payloads (unlike Map.copyOf / List.copyOf
 * which throw NullPointerException on null map values or list elements).
 */
public final class CollectionUtils {

    private CollectionUtils() {
    }

    public static <K, V> Map<K, V> unmodifiableMap(Map<K, V> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }

    public static <K, V> Map<K, V> mutableMap(Map<K, V> source) {
        if (source == null || source.isEmpty()) {
            return new LinkedHashMap<>();
        }
        return new LinkedHashMap<>(source);
    }

    public static <T> List<T> unmodifiableList(List<T> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(source));
    }

    public static <T> List<T> mutableList(List<T> source) {
        if (source == null || source.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(source);
    }

    public static List<Map<String, Object>> unmodifiableListOfMaps(List<Map<String, Object>> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> copy = new ArrayList<>(source.size());
        for (Map<String, Object> item : source) {
            copy.add(unmodifiableMap(item));
        }
        return Collections.unmodifiableList(copy);
    }

    public static List<Map<String, Object>> mutableListOfMaps(List<Map<String, Object>> source) {
        if (source == null || source.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> copy = new ArrayList<>(source.size());
        for (Map<String, Object> item : source) {
            copy.add(mutableMap(item));
        }
        return copy;
    }
}
