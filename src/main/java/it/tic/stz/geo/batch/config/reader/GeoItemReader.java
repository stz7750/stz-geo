/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config.reader
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 9. 14.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/09/14 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config.reader;

import it.tic.stz.geo.batch.domain.Geo;
import it.tic.stz.geo.common.util.ShpUtil;
import org.geotools.data.shapefile.shp.ShapefileReader.Record;
import lombok.RequiredArgsConstructor;
import org.geotools.data.shapefile.dbf.DbaseFileReader;
import org.geotools.data.shapefile.files.ShpFiles;
import org.geotools.data.shapefile.shp.ShapefileReader;
import org.jspecify.annotations.Nullable;
import org.locationtech.jts.geom.GeometryFactory;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemStreamReader;

import java.io.IOException;
import java.util.Map;


@RequiredArgsConstructor
public class GeoItemReader implements ItemStreamReader<Map<String, Object>> {
    
    private final String filePath;
    private ShapefileReader shapefileReader;
    private DbaseFileReader dbaseFileReader;
    
    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        try {
            ShpFiles convert = ShpUtil.convert(filePath);
            GeometryFactory geometryFactory = new GeometryFactory();
            String encoding = ShpUtil.readShapeFileEncoding(filePath, "MS949");
            this.shapefileReader = ShpUtil.shpReader(convert, true, false, geometryFactory);
            this.dbaseFileReader = ShpUtil.dbfReader(convert, false, encoding);
        } catch (IOException e) {
            throw new ItemStreamException("Failed to open shapefile reader. filePath=" + filePath, e);
        }
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        ItemStreamReader.super.update(executionContext);
    }

    @Override
    public void close() throws ItemStreamException {
        if(shapefileReader != null) {
            try {
                shapefileReader.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        
        if(dbaseFileReader != null) {
            try {
                dbaseFileReader.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public @Nullable Map<String, Object> read() throws Exception {
        if (!shapefileReader.hasNext() || !dbaseFileReader.hasNext()) {
            return null;
        }

        Record record = shapefileReader.nextRecord();
        Object[] attrs = dbaseFileReader.readEntry();

        return ShpUtil.convertOne(record, attrs, dbaseFileReader.getHeader());
    }
}
