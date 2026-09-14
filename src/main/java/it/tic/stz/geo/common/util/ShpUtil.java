/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.common.util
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
package it.tic.stz.geo.common.util;

import org.geotools.api.data.DataStoreFinder;
import org.geotools.data.shapefile.shp.ShapefileReader.Record;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.ShapefileDataStoreFactory;
import org.geotools.data.shapefile.dbf.DbaseFileHeader;
import org.geotools.data.shapefile.dbf.DbaseFileReader;
import org.geotools.data.shapefile.files.ShpFiles;
import org.geotools.data.shapefile.shp.ShapefileReader;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class ShpUtil {
    
    private static final String ENCODING = "UTF-8";

    public static ShpFiles convert(String filePath) throws MalformedURLException {
        return new ShpFiles(filePath);
    }
    
    public static ShapefileReader shpReader(ShpFiles shp, boolean strict , boolean mapped , GeometryFactory geometryFactory) throws IOException {
        return new ShapefileReader(shp, strict, mapped, geometryFactory);
    }
    
    public static DbaseFileReader dbfReader(ShpFiles dbf, boolean mappedBuffer, String charsetNm) throws IOException{
        Charset charset = Charset.forName(charsetNm.isEmpty() ? ENCODING : charsetNm);
        return new DbaseFileReader(dbf, mappedBuffer, charset);
    }
    
    public static Integer getEpsgCode(CoordinateReferenceSystem shape) throws FactoryException {
        return CRS.lookupEpsgCode(shape, false);
    } 
    
    
    public static String readShapeFileEncoding(String shapeFilePath, String defaultEncoding) throws IOException {
		
		Path path = Paths.get(shapeFilePath);
		String parentPath = path.getParent().toAbsolutePath().toString();
		String pureName = StringUtils.stripFilenameExtension(path.getFileName().toString());
		
		String encoding;
		Path cstFilePath = Paths.get(parentPath, pureName + ".cst");
		Path cpgFilePath = Paths.get(parentPath, pureName + ".cpg");
		
		if (Files.exists(cpgFilePath)) {
			byte[] bytes = Files.readAllBytes(cpgFilePath);
			encoding = new String(bytes);
		}
		else if (Files.exists(cstFilePath)) {
			byte[] bytes = Files.readAllBytes(cstFilePath);
			encoding = new String(bytes);
		}
		else {
			encoding = StringUtils.hasText(defaultEncoding) ? defaultEncoding : ENCODING;
		}
		return encoding.trim();
	}
    
    public static ShapefileDataStore getShpFileDataStore(String shpFilePath , String encoding) throws IOException {
        encoding = encoding.isEmpty() ? ENCODING : encoding;

        URL url = new File(shpFilePath).toURI().toURL();
        
        String fileEncoding = readShapeFileEncoding(shpFilePath, encoding);
        Map<String, Serializable> param = new HashMap<>();
        param.put(ShapefileDataStoreFactory.URLP.key , url);
        param.put(ShapefileDataStoreFactory.DBFCHARSET.key, fileEncoding);
        return (ShapefileDataStore) DataStoreFinder.getDataStore(param); 
    }
    
    
    public static Map<String, Object> convertOne(Record record, Object[] attrs, DbaseFileHeader header) {
        Map<String, Object> row = new LinkedHashMap<>();
    
        for (int i = 0; i < header.getNumFields(); i++) {
            String columnName = header.getFieldName(i);
            Object value = attrs[i];
    
            row.put(columnName, value);
        }
        
        Geometry geometry = (Geometry) record.shape();
        
        row.put("geom", geometry);
        row.put("GEOM_WKT", geometry.toText());
    
        return row;
    }
    
    public static <T> List<T> convertToList(String shpFilePath, String encoding, Class<T> dtoType) throws Exception {
        
        List<T> result = new ArrayList<>();
        
        ShpFiles shp = convert(shpFilePath);
        GeometryFactory geometryFactory = new GeometryFactory();
        ShapefileReader shapefileReader = shpReader(shp, true, false, geometryFactory);
        DbaseFileReader dbaseFileReader = dbfReader(shp, false, encoding.isEmpty() ? ENCODING: encoding);

        while (shapefileReader.hasNext() && dbaseFileReader.hasNext()) {
            ShapefileReader.Record record = shapefileReader.nextRecord();
            Object[] attrs = dbaseFileReader.readEntry();   // 이 행의 속성값들
        
            Geometry shape = (Geometry) record.shape();
            Point centroid = shape.getCentroid();
            
            Object[] values = buildValues(dtoType, attrs, centroid);

            T dto = createRecord(dtoType, values);
            result.add(dto);
        }
        return result;
    }
    
    
    private static <T> T createRecord(Class<T> dtoType, Object[] values) throws Exception {
        RecordComponent[] components = dtoType.getRecordComponents();
    
        Class<?>[] parameterTypes = Arrays.stream(components)
                .map(RecordComponent::getType)
                .toArray(Class<?>[]::new);
    
        Constructor<T> constructor = dtoType.getDeclaredConstructor(parameterTypes);
    
        Object[] converted = new Object[values.length];
    
        for (int i = 0; i < values.length; i++) {
            converted[i] = convertValue(values[i], parameterTypes[i]);
        }
    
        return constructor.newInstance(converted);
    }
    
    
    private static Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }
    
        if (targetType.isInstance(value)) {
            return value;
        }
    
        if (targetType == Long.class || targetType == long.class) {
            return ((Number) value).longValue();
        }
    
        if (targetType == Integer.class || targetType == int.class) {
            return ((Number) value).intValue();
        }
    
        if (targetType == Double.class || targetType == double.class) {
            return ((Number) value).doubleValue();
        }
    
        if (targetType == String.class) {
            return value.toString();
        }
    
        return value;
    }
    
    private static Object[] buildValues(Class<?> dtoType, Object[] attrs, Point centroid) {
        RecordComponent[] components = dtoType.getRecordComponents();
    
        Object[] values = new Object[components.length];
    
        for (int i = 0; i < components.length; i++) {
            String fieldName = components[i].getName();
    
            if ("lon".equals(fieldName) || "x".equals(fieldName)) {
                values[i] = centroid.getX();
            } else if ("lat".equals(fieldName) || "y".equals(fieldName)) {
                values[i] = centroid.getY();
            } else {
                values[i] = attrs[i];
            }
        }
    
        return values;
    }
} 
