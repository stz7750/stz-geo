/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : sBatch-it.tic.stz.sbatch.batch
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

import java.util.List;

public class SqlBuilder {

    public static SelectSqlBuilder select(List<String> cols) {
        return new SelectSqlBuilder(cols);
    }
    
    public static InsertSqlBuilder insert(String table) {
        return new InsertSqlBuilder(table);
    }
    
    public static UpdateSqlBuilder update(String table) {
        return new UpdateSqlBuilder(table);
    }
    
    public static MergeSqlBuilder mergeInto(String table) {
        return new MergeSqlBuilder(table);
    }
    
    public static DeleteSqlBuilder delete(String table) {
        return new DeleteSqlBuilder(table);
    }
}
