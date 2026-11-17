/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : MergeSqlBuilder.java.java
 * 📁 PACKAGE  : sBatch-it.tic.stz.sbatch.batch.sql
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 9. 10.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/09/10 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.common.sql;

import java.util.ArrayList;
import java.util.List;

public class MergeSqlBuilder {
    
    private final String table;
    private String using;
    private String on;
    private final List<String> matchedSets = new ArrayList<>();
    private final List<String> insertCols = new ArrayList<>();
    private final List<String> insertValues = new ArrayList<>();
    
    public MergeSqlBuilder(String table) {
        this.table = table;
    }
    
    public MergeSqlBuilder using(String source) {
        this.using = source;
        return this;
    }
    
    public MergeSqlBuilder using(SelectSqlBuilder selectSql, String alias) {
        this.using = "(\n\t\t" + selectSql.build().replace("\n", "\n\t\t") + "\n\t) " + alias;
        return this;
    }
    
    public MergeSqlBuilder on(String condition) {
        this.on = condition;
        return this;
    }
    
    public MergeSqlBuilder whenMatchedUpdateSet(String assignment) {
        this.matchedSets.add(assignment);
        return this;
    }
    
    public MergeSqlBuilder whenMatchedUpdateSet(String column, String value) {
        this.matchedSets.add(column + " = " + value);
        return this;
    }
    
    public MergeSqlBuilder whenNotMatchedInsert(List<String> cols, List<String> values) {
        this.insertCols.addAll(cols);
        this.insertValues.addAll(values);
        return this;
    }
    
    public String build() {
        if (using == null || using.isBlank()) {
            throw new IllegalStateException("merge using 절은 필수입니다.");
        }
        
        if (on == null || on.isBlank()) {
            throw new IllegalStateException("merge on 절은 필수입니다.");
        }
        
        if (matchedSets.isEmpty() && insertCols.isEmpty()) {
            throw new IllegalStateException("merge matched 또는 not matched 절은 하나 이상 필요합니다.");
        }
        
        if (insertCols.size() != insertValues.size()) {
            throw new IllegalStateException("merge insert 컬럼과 값의 개수가 맞지 않습니다.");
        }
        
        StringBuilder sql = new StringBuilder();
        sql.append("merge into\n\t")
                .append(table);
        
        sql.append("\nusing\n\t")
                .append(using);
        
        sql.append("\non\n\t")
                .append(on);
        
        if (!matchedSets.isEmpty()) {
            sql.append("\nwhen matched then\n\tupdate set\n\t\t")
                    .append(String.join(",\n\t\t", matchedSets));
        }
        
        if (!insertCols.isEmpty()) {
            sql.append("\nwhen not matched then\n\tinsert\n\t(\n\t\t")
                    .append(String.join(",\n\t\t", insertCols))
                    .append("\n\t)\n\tvalues\n\t(\n\t\t")
                    .append(String.join(",\n\t\t", insertValues))
                    .append("\n\t)");
        }
        
        return sql.toString();
    }
}
