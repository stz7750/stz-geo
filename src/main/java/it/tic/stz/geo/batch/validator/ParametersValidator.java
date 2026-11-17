/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.validator
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 6.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/06 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.validator;

import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersValidator;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

@Component
public class ParametersValidator implements JobParametersValidator {

    @Override
    public void validate(JobParameters parameters)
            throws InvalidJobParametersException {

        String directoryPath = parameters.getString("baseDirectory");
        String requestDate = parameters.getString("requestDate");
        
        
        if (requestDate == null || !requestDate.matches("[0-9]{8}")) {
            throw new InvalidJobParametersException(
                    "requestDate는 yyyyMMdd 형식의 8자리 숫자여야 합니다."
            );
        }
        
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("uuuuMMdd")
                .withResolverStyle(ResolverStyle.STRICT);
        
        try {
            LocalDate date = LocalDate.parse(requestDate, formatter);
        } catch (DateTimeParseException e) {
            throw new InvalidJobParametersException(
                    "유효하지 않은 날짜입니다: " + requestDate
            );
        }
            

        if (directoryPath == null || directoryPath.isBlank()) {
            throw new InvalidJobParametersException(
                    "baseDirectory는 필수입니다."
            );
        }

        final Path directory;
        try {
            directory = Path.of(directoryPath);
        } catch (InvalidPathException e) {
            throw new InvalidJobParametersException(
                    "올바른 디렉터리 경로가 아닙니다."
            );
        }

        if (!Files.isDirectory(directory)) {
            throw new InvalidJobParametersException(
                    "디렉터리가 없거나 확인할 수 없습니다: " + directoryPath
            );
        }

        if (!Files.isReadable(directory)) {
            throw new InvalidJobParametersException(
                    "디렉터리를 읽을 수 없습니다: " + directoryPath
            );
        }
    }
}
