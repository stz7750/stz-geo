/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : UpdateSqlBuilder.java.java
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

public class UpdateSqlBuilder {
    
    private final String table;
    private final List<String> sets = new ArrayList<>();
    private final List<String> froms = new ArrayList<>();
    private final List<String> conditions = new ArrayList<>();
    
    public UpdateSqlBuilder(String table) {
        this.table = table;
    }
    
    public UpdateSqlBuilder set(String assignment) {
        this.sets.add(assignment);
        return this;
    }
    
    public UpdateSqlBuilder set(String column, String value) {
        this.sets.add(column + " = " + value);
        return this;
    }
    
    public UpdateSqlBuilder from(String table) {
        this.froms.add(table);
        return this;
    }
    
    public UpdateSqlBuilder where(String condition) {
        this.conditions.add(condition);
        return this;
    }
    
    public String build() {
        if (sets.isEmpty()) {
            throw new IllegalStateException("update set 절은 필수입니다.");
        }
        
        StringBuilder sql = new StringBuilder();
        sql.append("update\n\t")
                .append(table);
        
        sql.append("\nset\n\t")
                .append(String.join(",\n\t", sets));
        
        if (!froms.isEmpty()) {
            sql.append("\nfrom\n\t")
                    .append(String.join(",\n\t", froms));
        }
        
        if (!conditions.isEmpty()) {
            sql.append("\nwhere \n\t")
                    .append(String.join(" and\n\t", conditions));
        }
        
        return sql.toString();
    }
}
