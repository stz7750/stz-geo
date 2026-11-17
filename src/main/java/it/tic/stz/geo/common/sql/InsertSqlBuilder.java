/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : InsertSqlBuilder.java.java
 * 📁 PACKAGE  : sBatch-it.tic.stz.sbatch.batch.sql
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 9. 9.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/09/09 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.common.sql;

import java.util.ArrayList;
import java.util.List;

public class InsertSqlBuilder {
    
    private final String table;
    private final List<String> cols = new ArrayList<>();
    private final List<String> values = new ArrayList<>();
    private final List<String> suffixes = new ArrayList<>();
    private SelectSqlBuilder selectSql;
    
    public InsertSqlBuilder(String table) {
        this.table = table;
    }
    
    public InsertSqlBuilder columns(List<String> cols) {
        this.cols.addAll(cols);
        return this;
    }
    
    public InsertSqlBuilder values(List<String> values) {
        this.values.addAll(values);
        return this;
    }
    
    public InsertSqlBuilder select(SelectSqlBuilder selectSql) {
        this.selectSql = selectSql;
        return this;
    }
    
    public InsertSqlBuilder suffix(String suffix) {
        this.suffixes.add(suffix);
        return this;
    }
    
    public String build() {
        if (!values.isEmpty() && selectSql != null) {
            throw new IllegalStateException("insert values와 insert select는 같이 사용할 수 없습니다.");
        }
        
        if (!values.isEmpty() && cols.size() != values.size()) {
            throw new IllegalStateException("insert 컬럼과 값의 개수가 맞지 않습니다.");
        }
        
        StringBuilder sql = new StringBuilder();
        sql.append("insert into\n\t")
                .append(table);
        
        if (!cols.isEmpty()) {
            sql.append("\n(\n\t")
                    .append(String.join(",\n\t", cols))
                    .append("\n)");
        }
        
        if (!values.isEmpty()) {
            sql.append("\nvalues\n(\n\t")
                    .append(String.join(",\n\t", values))
                    .append("\n)");
        }
        
        if (selectSql != null) {
            sql.append("\n")
                    .append(selectSql.build());
        }
        
        if (!suffixes.isEmpty()) {
            sql.append("\n")
                    .append(String.join("\n", suffixes));
        }
        
        return sql.toString();
    }
}
