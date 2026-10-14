package it.tic.stz.geo.web.service;

import it.tic.stz.geo.batch.adapter.AddressLinkageAdapter;
import it.tic.stz.geo.batch.domain.RoadAsset.RoadAssetParam;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.common.util.UnzipUtil;
import it.tic.stz.geo.web.exception.ApiException;
import it.tic.stz.geo.web.exception.ExceptionMessage;
import kr.go.ads.client.ReceiveData;
import kr.go.ads.client.ReceiveDatas;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

@Slf4j
@Service
public class AddressLinkageService {
    private static final String RESPONSE_SUCCESS = "P0000";
    private static final String RESPONSE_ALREADY_RECEIVED = "P1000";

    private final AddressLinkageAdapter addressLinkageAdapter;
    private final JobOperator jobOperator;
    private final Job linkageJob;

    public AddressLinkageService(AddressLinkageAdapter addressLinkageAdapter, JobOperator jobOperator,
            @Qualifier("linkageJobKey") Job linkageJob) {
        this.addressLinkageAdapter = addressLinkageAdapter;
        this.jobOperator = jobOperator;
        this.linkageJob = linkageJob;
    }

    public StzMap download(RoadAssetParam params, String importRun) {
        try {
            Set<String> requestDates = new TreeSet<>();
            List<ReceiveDatas> results = addressLinkageAdapter.downloadCall(params);
            for (ReceiveDatas result : results) {
                String responseCode = result.getResCode();
                if (result.getResult() == 0 && RESPONSE_ALREADY_RECEIVED.equals(responseCode)) continue;
                if (result.getResult() != 0 || !RESPONSE_SUCCESS.equals(responseCode)
                        || result.getReceiveDatas().stream().anyMatch(file -> !RESPONSE_SUCCESS.equals(file.getResCode())
                                    || !Path.of(file.getFilePath()).getFileName().toString()
                                            .toLowerCase(Locale.ROOT).endsWith(".zip")))
                    throw new ApiException(ExceptionMessage.EXTERNAL_API_ERROR, "주소자료 다운로드에 실패했습니다.");
                for (ReceiveData file : result.getReceiveDatas()) {
                    Path zipFile = Path.of(file.getFilePath());
                    String fileName = zipFile.getFileName().toString();
                    Path directory = zipFile.getParent().resolve(fileName.substring(0, fileName.length() - 4));
                    UnzipUtil.unzip(zipFile.toString(), directory.toString());
                    requestDates.add(file.getFileDate());
                    log.info("주소자료 압축 해제 완료: {}", directory);
                }
            }
            for (String requestDate : requestDates) {
                JobParametersBuilder builder = new JobParametersBuilder().addString("requestDate", requestDate);
                if (importRun != null && !importRun.isBlank()) builder.addString("importRun", importRun);
                JobExecution execution = jobOperator.start(linkageJob, builder.toJobParameters());
                log.info("주소자료 연계 배치 시작: requestDate={}, executionId={}", requestDate, execution.getId());
            }
            StzMap data = new StzMap();
            data.put("status", "OK");
            data.put("requestDates", requestDates);
            return data;
        } catch (Exception e) {
            if (e instanceof ApiException apiException) throw apiException;
            log.error("주소자료 다운로드, 압축 해제 또는 배치 시작 실패", e);
            throw new ApiException(ExceptionMessage.INTERNAL_SERVER_ERROR,
                    "주소자료 다운로드, 압축 해제 또는 배치 시작에 실패했습니다.");
        }
    }
}
