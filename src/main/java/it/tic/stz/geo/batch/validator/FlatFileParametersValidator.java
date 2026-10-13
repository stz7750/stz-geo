package it.tic.stz.geo.batch.validator;

import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersValidator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class FlatFileParametersValidator implements JobParametersValidator {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("uuuuMMddHHmmss").withResolverStyle(ResolverStyle.STRICT);

    @Override
    public void validate(JobParameters parameters) throws InvalidJobParametersException {
        String type = parameters.getString("type");
        if ("SIDO".equals(type)) {
            String path = parameters.getString("filePath");
            if (path == null || path.isBlank()) {
                throw new InvalidJobParametersException("filePath는 필수입니다.");
            }
            return;
        }
        if (!"RESTAURANTS".equals(type)) {
            throw new InvalidJobParametersException("type은 SIDO 또는 RESTAURANTS여야 합니다.");
        }
        try {
            String from = parameters.getString("updatedFrom");
            String before = parameters.getString("updatedBefore");
            if (from == null || before == null || !from.matches("\\d{14}") || !before.matches("\\d{14}")) {
                throw new IllegalArgumentException();
            }
            if (!LocalDateTime.parse(from, FORMAT).isBefore(LocalDateTime.parse(before, FORMAT))) {
                throw new IllegalArgumentException();
            }
        } catch (RuntimeException e) {
            throw new InvalidJobParametersException(
                    "updatedFrom/updatedBefore는 유효한 yyyyMMddHHmmss이며 시작이 종료보다 빨라야 합니다.");
        }
        Long pageSize = parameters.getLong("pageSize");
        if (pageSize != null && (pageSize < 1 || pageSize > 100)) {
            throw new InvalidJobParametersException("pageSize는 1~100이어야 합니다.");
        }
    }
}
