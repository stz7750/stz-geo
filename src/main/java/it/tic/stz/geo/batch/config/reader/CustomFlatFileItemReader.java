package it.tic.stz.geo.batch.config.reader;

import it.tic.stz.geo.common.FlatFileType;
import it.tic.stz.geo.common.util.StzMap;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.batch.infrastructure.item.file.MultiResourceItemReader;
import org.springframework.core.io.Resource;

import java.io.IOException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Comparator;
import java.util.Objects;
import java.util.Set;

@Configuration
public class CustomFlatFileItemReader {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT);

    @Bean
    @StepScope
    public MultiResourceItemReader<StzMap> fileItemReader(
            @Value("#{jobParameters['filePath']}") String filePath,
            @Value("#{jobParameters['fileType']}") String fileType,
            @Value("#{jobParameters['directoryPath']}") String directoryPath,
            @Value("#{jobParameters['filePattern']}") String filePattern
    ) throws IOException {
        FlatFileType type = FlatFileType.valueOf(fileType);
        var resources = FlatFileResources.resolve(filePath, directoryPath, filePattern, type);
        var reader = new StableMultiResourceItemReader<StzMap>(resources, delegateReader(type));
        reader.setName("flatfileMultiReader");
        reader.setResources(resources);
        reader.setComparator(Comparator.comparing(Resource::getDescription));
        reader.setStrict(true);
        reader.setSaveState(true);
        return reader;
    }

    public MultiResourceItemReader<StzMap> fileItemReader(String filePath, String fileType)
            throws IOException {
        return fileItemReader(filePath, fileType, null, null);
    }

    private FlatFileItemReader<StzMap> delegateReader(FlatFileType type) {
        return new FlatFileItemReaderBuilder<StzMap>()
                .name("flatfileReader")
                .encoding(type.encoding())
                .linesToSkip(type.linesToSkip())
                .saveState(true)
                .delimited().delimiter(type.delimiter())
                .names(type.fieldNames())
                .fieldSetMapper(fields -> map(fields, type))
                .build();
    }

    private StzMap map(FieldSet fields, FlatFileType type) {
        StzMap item = new StzMap();
        for (String name : type.fieldNames()) {
            String value = fields.readString(name);
            item.put(name, value.isEmpty() ? null : value);
        }
        switch (type) {
            case SIDO -> item.put("useYn", switch (Objects.requireNonNull(fields.readString("useYn"))) {
                case "존재" -> "Y";
                case "폐지" -> "N";
                default -> throw new IllegalArgumentException("알 수 없는 폐지여부: " + fields.readString("useYn"));
            });
            case ROAD_CODE -> {
                for (String name : new String[]{"announcedDate", "abolishedDate"}) {
                    String value = fields.readString(name);
                    item.put(name, value.isEmpty() ? null : parseDate(value, name));
                }
            }
            case ADDRESS -> {
                buildingNumbers(fields, item);
                item.put("hasAssignedDetail", flag(fields, "hasAssignedDetail"));
                String announcedDate = fields.readString("announcedDate");
                item.put("announcedDate", announcedDate.isEmpty() ? null : parseDate(announcedDate, "announcedDate"));
            }
            case ADDRESS_JIBUN -> {
                for (String name : new String[]{"jibunSeq", "mainNo", "subNo"}) {
                    item.put(name, fields.readInt(name));
                }
                item.put("isMountain", flag(fields, "isMountain"));
                item.put("isPrimary", flag(fields, "isPrimary"));
            }
            case ADDRESS_DETAIL -> {
                buildingNumbers(fields, item);
                for (String name : new String[]{"dongSeq", "floorSeq", "hoSeq", "suffixSeq"}) {
                    item.put(name, fields.readLong(name));
                }
                item.put("isUnderground", fields.readString("isUnderground").isEmpty()
                        ? null : flag(fields, "isUnderground"));
            }
        }
        return item;
    }

    private void buildingNumbers(FieldSet fields, StzMap item) {
        item.put("buildingMainNo", fields.readInt("buildingMainNo"));
        item.put("buildingSubNo", fields.readInt("buildingSubNo"));
        String level = fields.readString("levelCode");
        if (!Set.of("0", "1", "2", "3").contains(level)) {
            throw new IllegalArgumentException("잘못된 levelCode: " + level);
        }
    }

    private boolean flag(FieldSet fields, String name) {
        return switch (fields.readString(name)) {
            case "0" -> false;
            case "1" -> true;
            default -> throw new IllegalArgumentException("잘못된 " + name + ": " + fields.readString(name));
        };
    }

    private LocalDate parseDate(String value, String name) {
        if (value == null || !value.matches("[0-9]{8}")) {
            throw new IllegalArgumentException(name + "는 yyyyMMdd 형식의 필수 값입니다.");
        }
        return LocalDate.parse(value, DATE_FORMAT);
    }
}
