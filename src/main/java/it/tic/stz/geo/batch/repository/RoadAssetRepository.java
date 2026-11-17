package it.tic.stz.geo.batch.repository;

import it.tic.stz.geo.batch.domain.RoadAsset;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoadAssetRepository {

    @Select("""
            <script>
                SELECT 
                    data_code,
                    data_name,
                    date_type 
                FROM
                    public.tb_road_assets
                WHERE
                    use_yn = 'Y'
                <if test="dataCode != null and dataCode != ''">
                    AND data_code = #{dataCode}
                </if>
                ORDER BY 
                    data_code
            </script>
            """)
    @ConstructorArgs({@Arg(column = "data_code", javaType = String.class), @Arg(column = "data_name", javaType = String.class), @Arg(column = "date_type", javaType = String.class)})
    List<RoadAsset> findEnabled(@Param("dataCode") String dataCode);

    default List<RoadAsset> findEnabled() { return findEnabled(null); }
}
