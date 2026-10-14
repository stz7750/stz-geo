/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.adaptor
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 12.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/12 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.adapter;

import it.tic.stz.geo.batch.domain.RoadAsset;
import it.tic.stz.geo.batch.repository.RoadAssetRepository;
import it.tic.stz.geo.common.util.StzMap;
import kr.go.ads.client.ReceiveData;
import kr.go.ads.client.ADSReceiver;
import kr.go.ads.client.ADSUtils;
import kr.go.ads.client.ReceiveDatas;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import it.tic.stz.geo.batch.domain.RoadAsset.RoadAssetParam;

@Component
public class AddressLinkageAdapter {

    private static final int REQUEST_SUCCESS = 0;
    private static final String RESPONSE_SUCCESS = "P0000";
    private static final String RESPONSE_ALREADY_RECEIVED = "P1000";

    private final RoadAssetRepository roadAssetRepository;
    private final String approvalKey;
    private final Path downloadDirectory;

    public AddressLinkageAdapter(RoadAssetRepository roadAssetRepository, @Value("${address.linkage.approval-key}") String approvalKey, @Value("${address.linkage.download-directory}") String downloadDirectory) {
        this.roadAssetRepository = roadAssetRepository;
        this.approvalKey = approvalKey;
        this.downloadDirectory = Path.of(downloadDirectory);
    }
    
    public List<ReceiveDatas> downloadCall(RoadAssetParam params) throws Exception {
        String dataCode = params == null || params.dataCode() == null || params.dataCode().isBlank() ? null : params.dataCode();
        List<ReceiveDatas> results = new ArrayList<>();
        String fromDate = params == null || params.fromDate() == null ? "" : params.fromDate();
        String toDate = params == null || params.toDate() == null ? "" : params.toDate();
        for (RoadAsset asset : roadAssetRepository.findEnabled(dataCode)) {
            results.add(download(asset.dataCode(), asset.dateType(), fromDate, toDate));
        }
        return results;
    }

    public ReceiveDatas download(String dataCode, String dateType, String fromDate, String toDate) throws Exception {
        if (approvalKey == null || approvalKey.isBlank() || "none".equals(approvalKey)) throw new IllegalStateException("주소정보 연계 승인키가 설정되지 않았습니다.");
        
        if (dataCode == null || !dataCode.matches("[0-9]{6}")) throw new IllegalArgumentException("자료 코드는 6자리 숫자여야 합니다.");
        Files.createDirectories(downloadDirectory);
        Path directory = Files.createTempDirectory(downloadDirectory, ".ads-" + dataCode + "-");

        ADSReceiver receiver = new ADSReceiver();
        receiver.setFilePath(directory.toString());
        receiver.setCreateDateDirectory(ADSUtils.YYYYMMDD);
        receiver.setUsingDate(ADSUtils.FILE_DATE);

        ReceiveDatas response = receiver.receiveAddr(approvalKey, dateType, dataCode, "Y", fromDate, toDate);
        for (ReceiveData file : response.getReceiveDatas()) {
            if (!RESPONSE_SUCCESS.equals(file.getResCode())) continue;
            String fileDate = file.getFileDate();
            if (fileDate == null || !fileDate.matches("[0-9]{8}")) throw new IllegalStateException("자료 기준일이 올바르지 않습니다: " + fileDate);
            Path source = Path.of(file.getFilePath());
            Path targetDirectory = downloadDirectory.resolve(fileDate).resolve(dataCode);
            Files.createDirectories(targetDirectory);
            Path target = targetDirectory.resolve(source.getFileName());
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            file.setFilePath(target.toAbsolutePath().toString());
        }
        // 실패 파일은 보존하고, 비어 있는 임시 수신 디렉터리만 정리한다.
        try (var paths = Files.walk(directory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                if (!Files.isDirectory(path)) continue;
                try (var entries = Files.list(path)) {
                    if (entries.findAny().isPresent()) continue;
                }
                Files.delete(path);
            }
        }
        return response;
    }

    // 날짜를 생략하면 자료 코드별 서버 수신 이력을 기준으로 요청한다.
    // 다운로드 성공은 DB 적재 성공을 의미하지 않는다.
    public List<DownloadResult> downloadEnabled() throws Exception {
        List<DownloadResult> results = new ArrayList<>();
        for (RoadAsset asset : roadAssetRepository.findEnabled()) results.add(downloadAsset(asset));
        return List.copyOf(results);
    }

    private DownloadResult downloadAsset(RoadAsset asset) throws Exception {
        ReceiveDatas response = download(asset.dataCode(), asset.dateType(), "", "");
        String code = response.getResCode();
        if (response.getResult() != REQUEST_SUCCESS) {
            throw new IllegalStateException("자료 수신 실패: " + asset.dataCode() + ", result=" + response.getResult() + ", code=" + code);
        }
        if (RESPONSE_ALREADY_RECEIVED.equals(code)) return new DownloadResult(asset.dataCode(), code, List.of());
        if (!RESPONSE_SUCCESS.equals(code)) throw new IllegalStateException("자료 요청 실패: " + asset.dataCode() + ", code=" + code);

        List<ReceiveData> files = response.getReceiveDatas(ADSUtils.UPDATE_ASC);
        for (ReceiveData file : files) {
            if (RESPONSE_SUCCESS.equals(file.getResCode())) continue;
            throw new IllegalStateException("개별 파일 수신 실패: " + asset.dataCode() + ", file=" + file.getFileName() + ", code=" + file.getResCode());
        }
        return new DownloadResult(asset.dataCode(), code, List.copyOf(files));
    }

    public record DownloadResult(String dataCode, String responseCode, List<ReceiveData> files) {}
}
