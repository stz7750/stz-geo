package it.tic.stz.geo.common.util;

import org.springframework.util.StringUtils;

/**
 * 문자열 표기법 변환을 지원하는 Utility Class 이다.
 */
public final class CaseUtil {

    private static final String CAMEL_CASE_PATTERN = "^[a-z]+(?:[A-Z][a-z0-9]*)*$";
    private static final String PASCAL_CASE_PATTERN = "^[A-Z][a-z0-9]*(?:[A-Z][a-z0-9]*)*$";
    private static final String SNAKE_CASE_PATTERN = "^[a-z0-9]+(?:_[a-z0-9]+)*$";
    private static final String KEBAB_CASE_PATTERN = "^[a-z0-9]+(?:-[a-z0-9]+)*$";

    private CaseUtil() {
    }

    public static String convert2CamelCase(String value) {
        String normalized = normalizeToUnderscore(value);
        if (!StringUtils.hasText(normalized)) {
            return "";
        }
        return CamelUtil.convert2CamelCase(normalized);
    }

    public static String convert2PascalCase(String value) {
        String camelCase = convert2CamelCase(value);
        if (!StringUtils.hasText(camelCase)) {
            return "";
        }
        return Character.toUpperCase(camelCase.charAt(0)) + camelCase.substring(1);
    }

    public static String convert2SnakeCase(String value) {
        return normalizeToUnderscore(value);
    }

    public static String convert2KebobCase(String value) {
        String snakeCase = convert2SnakeCase(value);
        if (!StringUtils.hasText(snakeCase)) {
            return "";
        }
        return snakeCase.replace('_', '-');
    }

    public static String convert2KebabCase(String value) {
        return convert2KebobCase(value);
    }

    public static boolean isCamelCase(String value) {
        return hasText(value) && value.trim().matches(CAMEL_CASE_PATTERN);
    }

    public static boolean isPascalCase(String value) {
        return hasText(value) && value.trim().matches(PASCAL_CASE_PATTERN);
    }

    public static boolean isSnakeCase(String value) {
        return hasText(value) && value.trim().matches(SNAKE_CASE_PATTERN);
    }

    public static boolean isKebobCase(String value) {
        return hasText(value) && value.trim().matches(KEBAB_CASE_PATTERN);
    }

    public static boolean isKebabCase(String value) {
        return isKebobCase(value);
    }

    public static boolean equalsIgnoreCaseStyle(String left, String right) {
        if (!hasText(left) && !hasText(right)) {
            return true;
        }
        if (!hasText(left) || !hasText(right)) {
            return false;
        }
        return normalizeToUnderscore(left).equals(normalizeToUnderscore(right));
    }

    private static String normalizeToUnderscore(String value) {
        if (!hasText(value)) {
            return "";
        }

        String trimmed = value.trim();
        StringBuilder builder = new StringBuilder();
        char previous = 0;

        for (int i = 0; i < trimmed.length(); i++) {
            char current = trimmed.charAt(i);

            if (isSeparator(current)) {
                appendUnderscore(builder);
                previous = current;
                continue;
            }

            if (Character.isUpperCase(current)) {
                if (builder.length() > 0
                        && builder.charAt(builder.length() - 1) != '_'
                        && (Character.isLowerCase(previous)
                        || Character.isDigit(previous)
                        || (Character.isUpperCase(previous) && hasNextLowerCase(trimmed, i)))) {
                    builder.append('_');
                }
                builder.append(Character.toLowerCase(current));
            } else {
                builder.append(Character.toLowerCase(current));
            }

            previous = current;
        }

        return trimUnderscore(builder.toString());
    }

    private static boolean isSeparator(char value) {
        return value == '_'
                || value == '-'
                || value == ' '
                || value == '.'
                || value == '/';
    }

    private static void appendUnderscore(StringBuilder builder) {
        if (builder.length() == 0 || builder.charAt(builder.length() - 1) == '_') {
            return;
        }
        builder.append('_');
    }

    private static boolean hasNextLowerCase(String value, int currentIndex) {
        if (currentIndex + 1 >= value.length()) {
            return false;
        }
        return Character.isLowerCase(value.charAt(currentIndex + 1));
    }

    private static String trimUnderscore(String value) {
        int start = 0;
        int end = value.length();

        while (start < end && value.charAt(start) == '_') {
            start++;
        }
        while (end > start && value.charAt(end - 1) == '_') {
            end--;
        }

        return value.substring(start, end);
    }

    private static boolean hasText(String value) {
        return StringUtils.hasText(value);
    }
}
