/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.partitioner
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 8.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/08 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.partitioner;


import it.tic.stz.geo.batch.exception.SkipException;
import it.tic.stz.geo.common.ShpType;
import it.tic.stz.geo.common.sql.SqlBuilder;
import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Slf4j
public class RoadMapPartitioner extends BasePartitioner {
    
    private final String tableNm = "public.tb_sido";
    private final String sidoCd = "sido_cd";
    private final String sidoNm = "sido_nm";
    
    private final String requestDate;
    private final String baseDirectory;
    private final boolean buildingGroup;


    @Override
    public void setDataSource(DataSource dataSource) {
        super.setDataSource(dataSource);
    }

    @Override
    public JdbcTemplate getJdbcTemplate() {
        return super.getJdbcTemplate();
    }

    @Override
    protected Map<String, ExecutionContext> callback(int gridSize) {
        
        int skipCnt = 0;
        
        String sql  = SqlBuilder.select(List.of("%s,LEFT(%s, 5) AS sido_code".formatted(sidoNm, sidoCd)))
                .from(tableNm)
                .where("parent_sido_cd IS NULL and use_yn = 'Y'")
                .orderBy("sido_cd")
                .build();
        
        List<StzMap> sidoList = StzMap.listHashMapToStzMap(getJdbcTemplate().queryForList(sql));
        
        if(sidoList.isEmpty()) {
            throw new IllegalStateException("처리할 시군구 코드가 존재하지 않습니다.");
        }
        
        Map<String, ExecutionContext> partitions = new LinkedHashMap<>();

        for (StzMap sido : sidoList) {
            String sidoName = sido.getString("sidoNm");
            String sidoCode = sido.getString("sidoCode");
        
            Path directory = Path.of(baseDirectory)
                    .resolve(requestDate)
                    .resolve(sidoName)
                    .resolve(sidoCode);
            
            if (Files.notExists(directory)) {
                log.info("지역 디렉터리 없음, 건너뜀: {}", directory);
                continue;
            }
            
            if (!Files.isDirectory(directory) || !Files.isReadable(directory)) {
                throw new IllegalStateException("지역 디렉터리에 접근할 수 없습니다: " + directory);
            }
            
            for (ShpType type : List.of(ShpType.TL_SPBD_BULD, ShpType.TL_SPBD_EQB,
                    ShpType.TL_SPBD_ENTRC, ShpType.TL_KODIS_BAS, ShpType.TL_SCCO_CTPRVN,
                    ShpType.TL_SCCO_SIG, ShpType.TL_SCCO_EMD, ShpType.TL_SCCO_LI)) {
                if ((type == ShpType.TL_SPBD_EQB) != buildingGroup) continue;
                Path shpFile = directory.resolve(type.getName() + ".shp");
                /*Path shxFile = directory.resolve(type.getName() + ".shx");
                Path dbfFile = directory.resolve(type.getName() + ".dbf");*/
            
                if (Files.notExists(shpFile)) {
                    log.info("SHP 파일 없음, 건너뜀: {}", shpFile);
                    continue; // 같은 지역의 다음 SHP 종류로
                }
            
                if (!Files.isRegularFile(shpFile) || !Files.isReadable(shpFile)) {
                    throw new IllegalStateException("SHP 파일을 읽을 수 없습니다: " + shpFile);
                }
            
                // SHP가 있다면 동반 파일 누락은 오류로 처리
                for (String extension : List.of(".dbf", ".shx")) {
                    Path companionFile = directory.resolve(type.getName() + extension);
            
                    if (!Files.isRegularFile(companionFile) || !Files.isReadable(companionFile)) {
                        /*if(skipCnt == ShpType.values().length) return throw new IllegalStateException("파일이 존재하지 않습니다.");*/
                        throw new IllegalStateException("동반 파일이 없거나 읽을 수 없습니다: " + companionFile);
                    }
                }
            
                ExecutionContext context = new ExecutionContext();
                context.putString("sidoCode", sidoCode);
                context.putString("directoryPath", directory.toString());
                context.putString("filePath", shpFile.toString());
                context.putString("sourceType", type.name());
            
                partitions.put("sido_" + sidoCode + "_" + type.name(), context);
            }
        }
        
        if (partitions.isEmpty()) throw new IllegalStateException("적재할 SHP 파일이 없습니다: " + Path.of(baseDirectory).resolve(requestDate));
        log.info("생성된 SHP 파티션 수: {}", partitions.size());
        return partitions;
    }
}
