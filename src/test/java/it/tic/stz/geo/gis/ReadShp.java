/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.gis
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 8. 31.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/08/31 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.gis;

import lombok.extern.slf4j.Slf4j;
import org.geotools.api.data.DataStoreFinder;
import org.geotools.api.data.SimpleFeatureSource;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.type.AttributeDescriptor;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.dbf.DbaseFileHeader;
import org.geotools.data.shapefile.dbf.DbaseFileReader;
import org.geotools.data.shapefile.files.ShpFiles;
import org.geotools.data.shapefile.shp.ShapefileReader;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.geotools.data.shapefile.shp.ShapefileReader.Record;
import org.locationtech.jts.geom.Point;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
public class ReadShp {
    
    @Test
    void readShpData() throws IOException {
        //File shp = new File("/Users/stz/Downloads/AL_D010_11_20260809/AL_D010_11_20260809.shp");
        File shpfile = new File("/Users/stz/Downloads/AL_D010_11_20260809/AL_D010_11_20260809.shp");
        ShpFiles shpfiles = new ShpFiles(shpfile);
        if (shpfile.isFile()) {
            GeometryFactory geometryFactory = new GeometryFactory();
            ShapefileReader r = new ShapefileReader(shpfiles, true, false, geometryFactory);
            DbaseFileReader d = new DbaseFileReader(shpfiles, false, Charset.forName("EUC-KR"));
            DbaseFileHeader header = d.getHeader();
            int numFields = header.getNumFields();
            for (int i = 0; i < numFields; i++) {
                log.info("field[{}] = {} ({})", i, header.getFieldName(i), header.getFieldClass(i).getSimpleName());
            }

            // 도형 + 속성 나란히 읽기
            while (r.hasNext() && d.hasNext()) {
                Record record = r.nextRecord();
                Object[] attrs = d.readEntry();   // 이 행의 속성값들
            
                Geometry shape = (Geometry) record.shape();
                Point centroid = shape.getCentroid();
            
                log.info("PNU : {}", attrs[1]);           // A2 고유번호 (인덱스는 헤더 출력 보고 확정)
                log.info("법정동명 : {}", attrs[3]);       // A4
                log.info("지번 : {}", attrs[4]);           // A5
                log.info("X : {}, Y : {}", centroid.getX(), centroid.getY());
                log.info("----------");
            }

            d.close();
            r.close();
        }
        //Map<String, Object> params = new HashMap<>();
        //params.put("url", shp.toURI().toURL());
        //params.put("charset", "EUC-KR");
        
        //ShapefileDataStore store = (ShapefileDataStore) DataStoreFinder.getDataStore(params);
        //SimpleFeatureSource source = store.getFeatureSource();
        
        //try (SimpleFeatureIterator it = source.getFeatures().features()) {
        //List<AttributeDescriptor> cols = source.getSchema().getAttributeDescriptors();
    
        // 헤더
        //StringBuilder header = new StringBuilder();
        //for (AttributeDescriptor ad : cols) {
        //    if (Geometry.class.isAssignableFrom(ad.getType().getBinding())) continue;
        //    header.append(String.format("%-22s| ", ad.getLocalName()));
        //}
        //log.info("{}",header);
        //log.info("-".repeat(header.length()));
        
        /*int count = 0;
        while (it.hasNext() && count++ < 20) {
            SimpleFeature f = it.next();
            StringBuilder row = new StringBuilder();
            for (AttributeDescriptor ad : cols) {
                if (Geometry.class.isAssignableFrom(ad.getType().getBinding())) continue;
                Object v = f.getAttribute(ad.getLocalName());
                row.append(String.format("%-22s| ", v == null ? "" : v));
            }
            log.info("{}",row);
        }*/
    }
        
        
        /*try {
            SimpleFeatureSource source = store.getFeatureSource();
            
            log.info("======= 필드 목록 ==========");
            log.info("샘플 데이터 : {}", source.getSchema());
        }finally {
            store.dispose();
        }*/
}

