/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : DeleteSqlBuilder.java.java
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

public class DeleteSqlBuilder {
    
    private final String table;
    
    public DeleteSqlBuilder(String table) {
        this.table = table;
    }
    
    public String build() {
        return "delete from " + table;
    }
    
    
}
