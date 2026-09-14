/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : sBatch-it.tic.stz.sbatch.batch.partition
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 9. 11.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/09/11 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.partitioner;

import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.Map;

public abstract class BasePartitioner implements Partitioner {
    
    private JdbcOperations jdbcTemplate;
    private String table;
    private String column;
    
    public void setTable(String table) {
        this.table = table;
    }
    
    public void setColumn(String column) {
        this.column = column;
    }
    
    public void setDataSource(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }
    
    @Override
    public final Map<String, ExecutionContext> partition(int gridSize) {
        return callback(gridSize);
    }

    protected abstract Map<String, ExecutionContext> callback(int gridSize);
}
