package it.tic.stz.geo.web.mapper;

import it.tic.stz.geo.common.util.StzMap;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.mapper
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 15.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/15 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
@Mapper
public interface AddrMapper {
    
    
    @Select("""
            <script>
                SELECT
                    road_addr,
                    road_addr_en,
                    jibun,
                    postal_code,
                    building_nm,
                    local_building_nm,
                    address_id,
                    ST_X(ST_Transform(ST_PointOnSurface(geom), 4326)) AS lon,
                    ST_Y(ST_Transform(ST_PointOnSurface(geom), 4326)) AS lat
                FROM
                    vw_address
                WHERE 
                    address_id IN (
                        SELECT adr_mng_no
                        FROM public.th_sgco_rnadr_mst
                        WHERE road_addr_search ILIKE '%' || #{search} || '%'
                        OR building_name_search ILIKE '%' || #{search} || '%'
                    )
                ORDER BY 
                    address_id, road_addr, jibun
                LIMIT #{size}
                OFFSET #{offset}
            </script>
            """)
    List<StzMap> selectAddr(@Param("search") String search, @Param("size") int size, @Param("offset") long offset);
}
