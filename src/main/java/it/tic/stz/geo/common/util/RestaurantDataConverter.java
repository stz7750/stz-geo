package it.tic.stz.geo.common.util;

import it.tic.stz.geo.common.RestaurantField;

import java.math.BigDecimal;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class RestaurantDataConverter {
    private RestaurantDataConverter() {}
    private static final DateTimeFormatter COMPACT_DATE = DateTimeFormatter
            .ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter COMPACT_TIME = DateTimeFormatter
            .ofPattern("uuuuMMddHHmmss").withResolverStyle(ResolverStyle.STRICT);

    public static StzMap convert(StzMap item) {
        StzMap result = new StzMap();
        for (RestaurantField field : RestaurantField.values()) {
            String value = item.getString(field.parameterName()).trim();
            try {
                Object converted = value.isEmpty() ? null : switch (field.sqlType()) {
                    case Types.NUMERIC -> new BigDecimal(value.replace(",", ""));
                    case Types.DATE -> java.sql.Date.valueOf(value.matches("\\d{8}")
                            ? LocalDate.parse(value, COMPACT_DATE) : LocalDate.parse(value));
                    case Types.TIMESTAMP -> java.sql.Timestamp.valueOf(value.matches("\\d{14}")
                            ? LocalDateTime.parse(value, COMPACT_TIME)
                            : LocalDateTime.parse(value.replace(' ', 'T')));
                    default -> value;
                };
                result.put(field.parameterName(), converted);
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("음식점 데이터 형식 오류: " + field.columnName());
            }
        }
        for (String required : new String[]{"opnAtmyGrpCd", "mngNo", "datUpdtPnt"}) {
            if (result.get(required) == null) {
                throw new IllegalArgumentException("음식점 필수 필드 누락: " + required);
            }
        }
        return result;
    }
}
