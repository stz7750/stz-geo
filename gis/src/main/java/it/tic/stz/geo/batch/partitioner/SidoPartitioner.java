/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.partitioner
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
package it.tic.stz.geo.batch.partitioner;

import it.tic.stz.geo.common.sql.SqlBuilder;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SidoPartitioner extends BasePartitioner{
    
    
    private final String tableNm = "public.tb_sido";
    private final String colNm = "sido_cd";
    private final String targetDirectory;
    private final String requestDate;
    
    public SidoPartitioner(String targetDirectory, String requestDate) {
        this.targetDirectory = targetDirectory;
        this.requestDate = requestDate;
    }
    private DataSource dataSource;
    
    @Override
    public void setDataSource(DataSource dataSource) {
        super.setDataSource(dataSource);
    }

    @Override
    protected Map<String, ExecutionContext> callback(int gridSize) {
        String sql = SqlBuilder
                .select(List.of("LEFT(%s, 2)".formatted(colNm)))
                .from(tableNm)
                .where("parent_sido_cd IS NULL and use_yn = 'Y'")
                .orderBy("sido_cd")
                .build();
        
        List<String> sidoCodes = getJdbcTemplate().queryForList(sql, String.class);
        
        if(sidoCodes.isEmpty()) {
            throw new IllegalStateException("처리할 시군구 코드가 존재하지 않습니다.");
        }
        
        Map<String, ExecutionContext> partitions = new LinkedHashMap<>();

        for (String sidoCode : sidoCodes) {
            String name = "AL_D010_%s_%s".formatted(sidoCode, requestDate);
        
            Path sidoDirectory = Path.of(targetDirectory).resolve(name);
            Path shpFile = sidoDirectory.resolve(name + ".shp");
        
            if (!Files.isDirectory(sidoDirectory)) {
                throw new IllegalStateException(
                        "시도 디렉터리가 없습니다: " + sidoDirectory
                );
            }
        
            if (!Files.isRegularFile(shpFile) || !Files.isReadable(shpFile)) {
                throw new IllegalStateException(
                        "SHP 파일이 없거나 읽을 수 없습니다: " + shpFile
                );
            }
        
            ExecutionContext context = new ExecutionContext();
            context.putString("sidoCode", sidoCode);
            context.putString("directoryPath", sidoDirectory.toString());
            context.putString("filePath", shpFile.toString());
        
            partitions.put("sido_" + sidoCode, context);
        }
        
        return partitions;
    }
    
}
