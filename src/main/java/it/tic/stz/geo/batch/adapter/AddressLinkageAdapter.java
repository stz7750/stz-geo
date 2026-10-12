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

import kr.go.ads.client.ADSReceiver;
import kr.go.ads.client.ADSUtils;
import kr.go.ads.client.ReceiveDatas;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class AddressLinkageAdapter {

    private final String approvalKey;
    private final Path downloadDirectory;

    public AddressLinkageAdapter(
            @Value("${address.linkage.approval-key}") String approvalKey,
            @Value("${address.linkage.download-directory}") String downloadDirectory
    ) {
        this.approvalKey = approvalKey;
        this.downloadDirectory = Path.of(downloadDirectory);
    }

    public ReceiveDatas download(
            String dataCode,
            String dateType,
            String fromDate,
            String toDate
    ) throws Exception {
        if (approvalKey == null || approvalKey.isBlank() || "none".equals(approvalKey)) throw new IllegalStateException("주소정보 연계 승인키가 설정되지 않았습니다.");
        
        Path directory = downloadDirectory.resolve(dataCode);
        Files.createDirectories(directory);

        ADSReceiver receiver = new ADSReceiver();
        receiver.setFilePath(directory.toString());
        receiver.setCreateDateDirectory(ADSUtils.YYYYMMDD);
        receiver.setUsingDate(ADSUtils.FILE_DATE);

        return receiver.receiveAddr(
                approvalKey,
                dateType,
                dataCode,
                "Y",
                fromDate,
                toDate
        );
    }
}
