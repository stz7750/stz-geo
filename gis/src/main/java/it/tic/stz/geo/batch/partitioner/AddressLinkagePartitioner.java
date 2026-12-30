package it.tic.stz.geo.batch.partitioner;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ExecutionContext;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RequiredArgsConstructor
public class AddressLinkagePartitioner extends BasePartitioner {

    // 자료 기준일 디렉터리: /Volumes/Public/address-update/20261012
    private final String targetDirectory;
    private final String extension;

    public AddressLinkagePartitioner(String targetDirectory) { this(targetDirectory, ".shp"); }

    @Override
    protected Map<String, ExecutionContext> callback(int gridSize) {
        Path directory = Path.of(targetDirectory);
        if (!Files.isDirectory(directory) || !Files.isReadable(directory)) throw new IllegalStateException("수신 디렉터리에 접근할 수 없습니다: " + directory);

        Map<String, ExecutionContext> partitions = new LinkedHashMap<>();
        try (var paths = Files.walk(directory)) {
            for (Path file : paths.filter(Files::isRegularFile).filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(extension)).sorted().toList()) {
                if (file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".deletion.txt")) continue;
                if (!Files.isReadable(file)) throw new IllegalStateException("수신 파일을 읽을 수 없습니다: " + file);
                String name = file.getFileName().toString();
                String stem = name.substring(0, name.length() - 4);
                String sourceType = stem.substring(stem.lastIndexOf('.') + 1).toUpperCase(Locale.ROOT);
                String lowerName = name.toLowerCase(Locale.ROOT);
                if (lowerName.startsWith("jibun_rnaddrkor_")) sourceType = "TH_SGCO_RNADR_LNBR";
                else if (lowerName.startsWith("rnaddrkor_")) sourceType = "TH_SGCO_RNADR_MST";
                else if (lowerName.startsWith("rneng_")) sourceType = "TH_SGCO_ENADR_MST";
                else if (lowerName.startsWith("rnspbd_adrdc_")) sourceType = "TH_RNSPBD_ADRDC";
                else if (lowerName.startsWith("rnspbt_adrdc_")) sourceType = "TH_RNSPBT_ADRDC";


                ExecutionContext context = new ExecutionContext();
                context.putString("filePath", file.toString());
                context.putString("directoryPath", file.getParent().toString());
                context.putString("sourceType", sourceType);
                partitions.put(directory.relativize(file).toString(), context);
            }
        } catch (IOException | UncheckedIOException e) {
            throw new IllegalStateException("수신 파일 조회 실패: " + directory, e);
        }
        return partitions;
    }
}
