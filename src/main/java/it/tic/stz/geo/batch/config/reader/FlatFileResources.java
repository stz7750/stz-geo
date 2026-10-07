package it.tic.stz.geo.batch.config.reader;

import it.tic.stz.geo.common.FlatFileType;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Comparator;

public final class FlatFileResources {
    private FlatFileResources() {}

    public static Resource[] resolve(String filePath, String directoryPath, String filePattern,
                                     FlatFileType type) throws IOException {
        boolean single = StringUtils.hasText(filePath);
        if (single == StringUtils.hasText(directoryPath)) {
            throw new IllegalArgumentException("filePath 또는 directoryPath 중 하나만 지정하세요.");
        }
        if (single) {
            if (StringUtils.hasText(filePattern)) {
                throw new IllegalArgumentException("filePattern은 directoryPath와 함께 사용하세요.");
            }
            Path path = Path.of(filePath).toAbsolutePath().normalize();
            requireReadableFile(path);
            return new Resource[]{new FileSystemResource(path)};
        }
        Path directory = Path.of(directoryPath).toAbsolutePath().normalize();
        if (!Files.isDirectory(directory) || !Files.isReadable(directory)) {
            throw new IllegalArgumentException("읽을 수 없는 디렉터리: " + directory);
        }
        String pattern = StringUtils.hasText(filePattern) ? filePattern : type.filePattern();
        if (pattern.contains("/") || pattern.contains("\\") || pattern.contains("**")) {
            throw new IllegalArgumentException("filePattern에는 하위 경로 없이 파일명 glob만 지정하세요.");
        }
        var matcher = FileSystems.getDefault().getPathMatcher("glob:" + nfc(pattern));
        Resource[] resources;
        try (var paths = Files.list(directory)) {
            resources = paths.filter(Files::isRegularFile)
                    .filter(path -> matcher.matches(Path.of(nfc(path.getFileName().toString()))))
                    .sorted(Comparator.comparing(Path::toString))
                    .map(FileSystemResource::new)
                    .toArray(Resource[]::new);
        }
        if (resources.length == 0) {
            throw new IllegalArgumentException("일치하는 파일이 없습니다: " + directory + " / " + pattern);
        }
        for (Resource resource : resources) {
            requireReadableFile(resource.getFile().toPath());
        }
        return resources;
    }

    private static void requireReadableFile(Path path) {
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new IllegalArgumentException("읽을 수 없는 파일: " + path);
        }
    }

    private static String nfc(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }
}
