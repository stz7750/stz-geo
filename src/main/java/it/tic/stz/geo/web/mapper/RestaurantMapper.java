package it.tic.stz.geo.web.mapper;

import it.tic.stz.geo.common.util.StzMap;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RestaurantMapper {
    @Select("""
        SELECT to_char(returned_at AT TIME ZONE 'Asia/Seoul', 'YYYYMMDDHH24MISS') AS "returnedAt"
        FROM public.tb_batch_history
        WHERE type = 'SCHEDULER'
          AND target_table = 'general_restaurants'
          AND status = 'RETURNED'
        ORDER BY returned_at DESC, history_id DESC
        LIMIT 1
        """)
    StzMap getRestaurantHist();
    
    @Insert("""
        <script>
        MERGE INTO general_restaurants AS target
        USING (
            VALUES
            <foreach collection="items" item="item" separator=",">
                (
                    CAST(#{item.opnAtmyGrpCd,jdbcType=VARCHAR} AS text),
                    CAST(#{item.mngNo,jdbcType=VARCHAR} AS text),
                    CAST(#{item.lcpmtYmd,jdbcType=VARCHAR} AS text),
                    CAST(#{item.salsSttsNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.clsbizYmd,jdbcType=DATE} AS date),
                    CAST(#{item.lctnArea,jdbcType=VARCHAR} AS text),
                    CAST(#{item.lctnZip,jdbcType=VARCHAR} AS text),
                    CAST(#{item.roadNmZip,jdbcType=VARCHAR} AS text),
                    CAST(#{item.bplcNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.bzstatSeNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.datUpdtSe,jdbcType=VARCHAR} AS text),
                    CAST(#{item.bldgPsnSeNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.fctryOfjbEmpCnt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.fctryProdwkEmpCnt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.fctrySlsposEmpCnt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.wtrspplFcltSeNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.mlPrctrCnt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.mltUtztnBsnsspYn,jdbcType=VARCHAR} AS text),
                    CAST(#{item.datUpdtPnt,jdbcType=TIMESTAMP} AS timestamp),
                    CAST(#{item.roadNmAddr,jdbcType=VARCHAR} AS text),
                    CAST(#{item.grdSeNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.grnamt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.hdofcEmpCnt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.dtlSalsSttsNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.dtlSalsSttsCd,jdbcType=VARCHAR} AS text),
                    CAST(#{item.fcltTotalScl,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.fmlPrctrCnt,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.salsSttsCd,jdbcType=VARCHAR} AS text),
                    CAST(#{item.bizplcSurrndSeNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.mrntAmount,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.snttnBzstatNm,jdbcType=VARCHAR} AS text),
                    CAST(#{item.trdtnBsnsspPrincFd,jdbcType=VARCHAR} AS text),
                    CAST(#{item.trdtnBsnsspDsgnNo,jdbcType=VARCHAR} AS text),
                    CAST(#{item.telno,jdbcType=VARCHAR} AS text),
                    CAST(#{item.crdInfoX,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.crdInfoY,jdbcType=NUMERIC} AS numeric),
                    CAST(#{item.lotnoAddr,jdbcType=VARCHAR} AS text),
                    CAST(#{item.hpg,jdbcType=VARCHAR} AS text),
                    CAST(#{item.lastMdfcnPnt,jdbcType=TIMESTAMP} AS timestamp)
                )
            </foreach>
        ) AS source (
            opn_atmy_grp_cd,
            mng_no,
            lcpmt_ymd,
            sals_stts_nm,
            clsbiz_ymd,
            lctn_area,
            lctn_zip,
            road_nm_zip,
            bplc_nm,
            bzstat_se_nm,
            dat_updt_se,
            bldg_psn_se_nm,
            fctry_ofjb_emp_cnt,
            fctry_prodwk_emp_cnt,
            fctry_slspos_emp_cnt,
            wtrsppl_fclt_se_nm,
            ml_prctr_cnt,
            mlt_utztn_bsnssp_yn,
            dat_updt_pnt,
            road_nm_addr,
            grd_se_nm,
            grnamt,
            hdofc_emp_cnt,
            dtl_sals_stts_nm,
            dtl_sals_stts_cd,
            fclt_total_scl,
            fml_prctr_cnt,
            sals_stts_cd,
            bizplc_surrnd_se_nm,
            mrnt_amount,
            snttn_bzstat_nm,
            trdtn_bsnssp_princ_fd,
            trdtn_bsnssp_dsgn_no,
            telno,
            crd_info_x,
            crd_info_y,
            lotno_addr,
            hpg,
            last_mdfcn_pnt
        )
        ON target.opn_atmy_grp_cd = source.opn_atmy_grp_cd
           AND target.mng_no = source.mng_no
        WHEN MATCHED AND (
            target.dat_updt_pnt IS NULL OR source.dat_updt_pnt >= target.dat_updt_pnt
        ) THEN UPDATE SET
            lcpmt_ymd = source.lcpmt_ymd,
            sals_stts_nm = source.sals_stts_nm,
            clsbiz_ymd = source.clsbiz_ymd,
            lctn_area = source.lctn_area,
            lctn_zip = source.lctn_zip,
            road_nm_zip = source.road_nm_zip,
            bplc_nm = source.bplc_nm,
            bzstat_se_nm = source.bzstat_se_nm,
            dat_updt_se = source.dat_updt_se,
            bldg_psn_se_nm = source.bldg_psn_se_nm,
            fctry_ofjb_emp_cnt = source.fctry_ofjb_emp_cnt,
            fctry_prodwk_emp_cnt = source.fctry_prodwk_emp_cnt,
            fctry_slspos_emp_cnt = source.fctry_slspos_emp_cnt,
            wtrsppl_fclt_se_nm = source.wtrsppl_fclt_se_nm,
            ml_prctr_cnt = source.ml_prctr_cnt,
            mlt_utztn_bsnssp_yn = source.mlt_utztn_bsnssp_yn,
            dat_updt_pnt = source.dat_updt_pnt,
            road_nm_addr = source.road_nm_addr,
            grd_se_nm = source.grd_se_nm,
            grnamt = source.grnamt,
            hdofc_emp_cnt = source.hdofc_emp_cnt,
            dtl_sals_stts_nm = source.dtl_sals_stts_nm,
            dtl_sals_stts_cd = source.dtl_sals_stts_cd,
            fclt_total_scl = source.fclt_total_scl,
            fml_prctr_cnt = source.fml_prctr_cnt,
            sals_stts_cd = source.sals_stts_cd,
            bizplc_surrnd_se_nm = source.bizplc_surrnd_se_nm,
            mrnt_amount = source.mrnt_amount,
            snttn_bzstat_nm = source.snttn_bzstat_nm,
            trdtn_bsnssp_princ_fd = source.trdtn_bsnssp_princ_fd,
            trdtn_bsnssp_dsgn_no = source.trdtn_bsnssp_dsgn_no,
            telno = source.telno,
            crd_info_x = source.crd_info_x,
            crd_info_y = source.crd_info_y,
            lotno_addr = source.lotno_addr,
            hpg = source.hpg,
            last_mdfcn_pnt = source.last_mdfcn_pnt
        WHEN NOT MATCHED THEN INSERT (
            opn_atmy_grp_cd,
            mng_no,
            lcpmt_ymd,
            sals_stts_nm,
            clsbiz_ymd,
            lctn_area,
            lctn_zip,
            road_nm_zip,
            bplc_nm,
            bzstat_se_nm,
            dat_updt_se,
            bldg_psn_se_nm,
            fctry_ofjb_emp_cnt,
            fctry_prodwk_emp_cnt,
            fctry_slspos_emp_cnt,
            wtrsppl_fclt_se_nm,
            ml_prctr_cnt,
            mlt_utztn_bsnssp_yn,
            dat_updt_pnt,
            road_nm_addr,
            grd_se_nm,
            grnamt,
            hdofc_emp_cnt,
            dtl_sals_stts_nm,
            dtl_sals_stts_cd,
            fclt_total_scl,
            fml_prctr_cnt,
            sals_stts_cd,
            bizplc_surrnd_se_nm,
            mrnt_amount,
            snttn_bzstat_nm,
            trdtn_bsnssp_princ_fd,
            trdtn_bsnssp_dsgn_no,
            telno,
            crd_info_x,
            crd_info_y,
            lotno_addr,
            hpg,
            last_mdfcn_pnt
        ) VALUES (
            source.opn_atmy_grp_cd,
            source.mng_no,
            source.lcpmt_ymd,
            source.sals_stts_nm,
            source.clsbiz_ymd,
            source.lctn_area,
            source.lctn_zip,
            source.road_nm_zip,
            source.bplc_nm,
            source.bzstat_se_nm,
            source.dat_updt_se,
            source.bldg_psn_se_nm,
            source.fctry_ofjb_emp_cnt,
            source.fctry_prodwk_emp_cnt,
            source.fctry_slspos_emp_cnt,
            source.wtrsppl_fclt_se_nm,
            source.ml_prctr_cnt,
            source.mlt_utztn_bsnssp_yn,
            source.dat_updt_pnt,
            source.road_nm_addr,
            source.grd_se_nm,
            source.grnamt,
            source.hdofc_emp_cnt,
            source.dtl_sals_stts_nm,
            source.dtl_sals_stts_cd,
            source.fclt_total_scl,
            source.fml_prctr_cnt,
            source.sals_stts_cd,
            source.bizplc_surrnd_se_nm,
            source.mrnt_amount,
            source.snttn_bzstat_nm,
            source.trdtn_bsnssp_princ_fd,
            source.trdtn_bsnssp_dsgn_no,
            source.telno,
            source.crd_info_x,
            source.crd_info_y,
            source.lotno_addr,
            source.hpg,
            source.last_mdfcn_pnt
        )
        </script>
        """)
    int mergeRestaurants(@Param("items") List<StzMap> items);
}
