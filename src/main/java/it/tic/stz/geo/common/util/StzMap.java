package it.tic.stz.geo.common.util;

import org.apache.commons.collections4.map.ListOrderedMap;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 입력 key 형식을 camelCase 로 정규화하는 공통 Map 구현체.
 * snake_case, kebab-case, PascalCase, 공백 구분 문자열을 모두 camelCase 로 저장한다.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public class StzMap extends ListOrderedMap {

    private static final long serialVersionUID = 6805676240645459914L;
    private final boolean preserveKeys;

    public StzMap() {
        this(false);
    }

    public StzMap(boolean preserveKeys) {
        super();
        this.preserveKeys = preserveKeys;
    }

    public StzMap(Map<?, ?> source) {
        this();
        putAll(source);
    }

    @Override
    public Object get(Object key) {
        return super.get(mapKey(key));
    }

    @Override
    public Object put(Object key, Object value) {
        return super.put(mapKey(key), value);
    }

    @Override
    public boolean containsKey(Object key) {
        return super.containsKey(mapKey(key));
    }

    @Override
    public Object remove(Object key) {
        return super.remove(mapKey(key));
    }

    @Override
    public void putAll(Map map) {
        if (map == null || map.isEmpty()) {
            return;
        }
        for (Object entryObject : map.entrySet()) {
            Map.Entry entry = (Map.Entry) entryObject;
            put(entry.getKey(), entry.getValue());
        }
    }

    public String getString(Object key) {
        Object obj = get(key);

        if (obj != null) {
            if (obj instanceof String) {
                return (String) obj;
            } else if (obj instanceof BigDecimal) {
                return ((BigDecimal) obj).stripTrailingZeros().toPlainString();
            } else if (obj instanceof Integer || obj instanceof Long || obj instanceof Float) {
                return String.valueOf(obj);
            } else if (obj instanceof Double doubleValue) {
                if (!Double.isNaN(doubleValue) && !Double.isInfinite(doubleValue)) {
                    return BigDecimal.valueOf(doubleValue).stripTrailingZeros().toPlainString();
                }
                return String.valueOf(obj);
            } else {
                return String.valueOf(obj);
            }
        }

        return "";
    }

    public Integer getInteger(Object key) {
        String value = getString(key);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value).intValue();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Long getLong(Object key) {
        String value = getString(key);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value).longValue();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Double getDouble(Object key) {
        String value = getString(key);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public BigDecimal getBigDecimal(Object key) {
        String value = getString(key);
        if (value.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Boolean getBoolean(Object key) {
        Object value = get(key);
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        String text = getString(key);
        if (text.isEmpty()) {
            return null;
        }
        if ("Y".equalsIgnoreCase(text) || "TRUE".equalsIgnoreCase(text) || "1".equals(text)) {
            return true;
        }
        if ("N".equalsIgnoreCase(text) || "FALSE".equalsIgnoreCase(text) || "0".equals(text)) {
            return false;
        }
        return null;
    }

    public StzMap getStzMap(Object key) {
        Object value = get(key);
        if (value instanceof StzMap stzMap) {
            return stzMap;
        }
        if (value instanceof Map<?, ?> mapValue) {
            return new StzMap(mapValue);
        }
        return null;
    }

    public LinkedHashMap<String, Object> convertToMap() {
        if (preserveKeys) {
            LinkedHashMap<String, Object> result = new LinkedHashMap<>();
            for (Object key : keySet()) {
                result.put(key == null ? null : String.valueOf(key), normalizeValue(get(key)));
            }
            return result;
        }
        return convertToMap(this);
    }

    private Object mapKey(Object key) {
        return preserveKeys ? key : normalizeKey(key);
    }

    public static StzMap fromMap(Map<String, Object> source) {
        return new StzMap(source);
    }

    public static LinkedHashMap<String, Object> convertToMap(Map<?, ?> source) {
        LinkedHashMap<String, Object> result = new LinkedHashMap<>();
        if (source == null || source.isEmpty()) {
            return result;
        }

        for (Map.Entry<?, ?> entry : source.entrySet()) {
            String key = normalizeKey(entry.getKey());
            result.put(key, normalizeValue(entry.getValue()));
        }
        return result;
    }

    public static Map<String, Object> mergeMapAndStzMap(Map<String, Object> map, StzMap stzMap) {
        LinkedHashMap<String, Object> result = convertToMap(map);
        result.putAll(convertToMap(stzMap));
        return result;
    }

    public static StzMap mergeStzMapAndMap(StzMap stzMap, Map<String, Object> map) {
        StzMap result = new StzMap(stzMap);
        result.putAll(map);
        return result;
    }

    public static List<StzMap> listHashMapToStzMap(List<? extends Map<String, Object>> list) {
        List<StzMap> returnList = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return returnList;
        }
        for (Map<String, Object> obj : list) {
            returnList.add(new StzMap(obj));
        }
        return returnList;
    }

    public static List<LinkedHashMap<String, Object>> listStzMapToHashMap(List<? extends StzMap> list) {
        List<LinkedHashMap<String, Object>> returnList = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return returnList;
        }
        for (StzMap stzMap : list) {
            returnList.add(convertToMap(stzMap));
        }
        return returnList;
    }

    public static StzMap linkedHashMapToStzMap(LinkedHashMap<String, Object> map) {
        return new StzMap(map);
    }

    public static String normalizeKey(Object key) {
        if (key == null) {
            return null;
        }

        String raw = String.valueOf(key).trim();
        if (raw.isEmpty()) {
            return raw;
        }

        if (CaseUtil.isCamelCase(raw)) {
            return raw;
        }

        if (CaseUtil.isSnakeCase(raw)
                || CaseUtil.isKebobCase(raw)
                || CaseUtil.isPascalCase(raw)) {
            return CaseUtil.convert2CamelCase(raw);
        }

        return CaseUtil.convert2CamelCase(raw);
    }

    private static Object normalizeValue(Object value) {
        if (value instanceof StzMap stzMap) {
            return stzMap.convertToMap();
        }
        if (value instanceof Map<?, ?> mapValue) {
            return convertToMap(mapValue);
        }
        if (value instanceof Collection<?> collection) {
            List<Object> normalizedList = new ArrayList<>();
            for (Object item : collection) {
                normalizedList.add(normalizeValue(item));
            }
            return normalizedList;
        }
        return value;
    }
}
