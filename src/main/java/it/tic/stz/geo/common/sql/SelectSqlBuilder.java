/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : SelectSqlBuilder.java.java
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
import java.util.concurrent.atomic.AtomicInteger;

public class SelectSqlBuilder {

    private final List<String> cols = new ArrayList<>();
    private String table;
    private final List<String> joins = new ArrayList<>();
    private final List<String> on = new ArrayList<>();
    private final List<String> conditions = new ArrayList<>();
    private final List<String> orderBys = new ArrayList<>();
    private String limit;
    private String offset;
    
    public SelectSqlBuilder(List<String> cols) {
        this.cols.addAll(cols);
    }

    public SelectSqlBuilder select(List<String> cols) {
        this.cols.addAll(cols);
        return this;
    }

    public SelectSqlBuilder from(String table) {
        this.table = table;
        return this;
    }

    public SelectSqlBuilder join(String joinTable) {
        this.joins.add(joinTable);
        return this;
    }

    public SelectSqlBuilder on(String conditions) {
        this.on.add(conditions);
        return this;
    }

    public SelectSqlBuilder where(String conditions) {
        this.conditions.add(conditions);
        return this;
    }
    
    public SelectSqlBuilder orderBy(String orderBy) {
        this.orderBys.add(orderBy);
        return this;
    }
    
    public SelectSqlBuilder limit(String limit) {
        this.limit = limit;
        return this;
    }
    
    public SelectSqlBuilder offset(String offset) {
        this.offset = offset;
        return this;
    }

    public String build() {
        StringBuilder sql = new StringBuilder();
        sql.append(buildSelectClause());

        sql.append("\n")
                .append(buildFromClause());

        if (joins.size() != on.size()) {
            throw new IllegalStateException("join과 on의 개수가 맞지 않습니다.");
        }

        AtomicInteger index = new AtomicInteger();
        joins.forEach(join -> {
            sql.append("\njoin \n\t")
                    .append(join)
                    .append("\non \n\t")
                    .append(on.get(index.getAndIncrement()));
        });
        
        if (!conditions.isEmpty()) {
            sql.append("\n")
                    .append(buildWhereClause());
        }
        
        if (!orderBys.isEmpty()) {
            sql.append("\norder by\n\t")
                    .append(String.join(",\n\t", orderBys));
        }
        
        if (limit != null) {
            sql.append("\nlimit\n\t")
                    .append(limit);
        }
        
        if (offset != null) {
            sql.append("\noffset\n\t")
                    .append(offset);
        }
        
        return sql.toString();
    }
    
    public String buildSelectClause() {
        return "select\n\t" + String.join(", \n\t", cols);
    }
    
    public String buildFromClause() {
        return "from\n\t" + table;
    }
    
    public String buildWhereClause() {
        return "where \n\t" + String.join(" and\n\t", conditions);
    }
}
