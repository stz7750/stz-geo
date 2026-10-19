/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.mapper
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 19.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/19 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.mapper;


import it.tic.stz.geo.common.util.StzMap;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DshBrdMapper {
    
    
    @Select("""
            <script>
                SELECT
                    hist.history_id,
                    hist.history_name,
                    hist.method_signature,
                    hist.type,
                    hist.returned_at,
                    hist.status,
                    hist.target_table
                FROM public.tb_batch_history AS hist
                <where>
                     <if test="type != null and type != ''">
                        hist.type = #{type}
                     </if>
                     <if test="status != null and status != ''">
                        and hist.status = #{status}
                     </if>
                </where>
            </script>
            """
    )
    List<StzMap> selectBtchHistList(@Param("type") String type, @Param("status") String status);
}
