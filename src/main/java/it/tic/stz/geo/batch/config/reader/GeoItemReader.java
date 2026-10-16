package it.tic.stz.geo.batch.config.reader;

import it.tic.stz.geo.common.util.ShpUtil;
import it.tic.stz.geo.batch.listener.TargetFileListener;
import it.tic.stz.geo.common.util.StzMap;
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
import java.util.ArrayList;
import java.util.Map;


@RequiredArgsConstructor
public class GeoItemReader implements ItemStreamReader<StzMap> {

    private static final int FILE_BUFFER_SIZE = 50 * 1024 * 1024;
    private static final String READ_COUNT_KEY = "geoReader.readCount";
    public static final String DBF_COLUMNS_KEY = "geoReader.dbfColumns";
    private long currentReadCount = 0L;
    
    private final String filePath;
    private ShapefileReader shapefileReader;
    private DbaseFileReader dbaseFileReader;
    
    
    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        try {
            long savedReadCount =
                    executionContext.getLong(READ_COUNT_KEY, 0L);
    
            ShpFiles convert = ShpUtil.convert(filePath);
            GeometryFactory geometryFactory = new GeometryFactory();
            String encoding = ShpUtil.readShapeFileEncoding(filePath, "MS949");
    
            this.shapefileReader = ShpUtil.bufferedShpReader(
                    convert, true, geometryFactory, FILE_BUFFER_SIZE
            );
            this.dbaseFileReader = ShpUtil.bufferedDbfReader(
                    convert, encoding, FILE_BUFFER_SIZE
            );
    
            var header = dbaseFileReader.getHeader();
            ArrayList<String> columns = new ArrayList<>();
            for (int i = 0; i < header.getNumFields(); i++) columns.add(header.getFieldName(i));
            executionContext.put(DBF_COLUMNS_KEY, columns);
            long totalCount = header.getNumRecords();
    
            if (savedReadCount < 0 || savedReadCount > totalCount) {
                throw new IllegalStateException(
                        "저장된 읽기 위치가 유효하지 않습니다: "
                                + savedReadCount + "/" + totalCount
                );
            }
    
            executionContext.putLong(
                    TargetFileListener.TOTAL_COUNT_KEY, totalCount
            );
    
            // 이전에 커밋한 레코드만큼 SHP와 DBF를 함께 이동합니다.
            for (long i = 0; i < savedReadCount; i++) {
                if (!shapefileReader.hasNext() || !dbaseFileReader.hasNext()) {
                    throw new IllegalStateException(
                            "저장된 위치에 도달하기 전에 파일이 끝났습니다: "
                                    + filePath + ", position=" + i
                    );
                }
    
                shapefileReader.nextRecord();
                dbaseFileReader.readEntry();
            }
    
            // 이후 read()에서 이 값부터 계속 증가합니다.
            currentReadCount = savedReadCount;
    
        } catch (IOException | RuntimeException e) {
            try {
                close();
            } catch (ItemStreamException closeError) {
                e.addSuppressed(closeError);
            }
    
            throw new ItemStreamException(
                    "Failed to open shapefile reader. filePath=" + filePath, e
            );
        }
    }


    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        executionContext.putLong(READ_COUNT_KEY, currentReadCount);
    }

    @Override
    public void close() throws ItemStreamException {
        IOException failure = null;
        if(shapefileReader != null) {
            try {
                shapefileReader.close();
            } catch (IOException e) {
                failure = e;
            } finally {
                shapefileReader = null;
            }
        }
        
        if(dbaseFileReader != null) {
            try {
                dbaseFileReader.close();
            } catch (IOException e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            } finally {
                dbaseFileReader = null;
            }
        }
        if (failure != null) {
            throw new ItemStreamException("Failed to close shapefile reader. filePath=" + filePath, failure);
        }
    }

    @Override
    public @Nullable StzMap read() throws Exception {
        boolean hasShape = shapefileReader.hasNext();
        boolean hasAttributes = dbaseFileReader.hasNext();

        if (hasShape != hasAttributes) {
            throw new IllegalStateException(
                    "SHP와 DBF의 레코드 수가 일치하지 않습니다: " + filePath
            );
        }

        if (!hasShape) {
            return null;
        }

        Record record = shapefileReader.nextRecord();
        Object[] attrs = dbaseFileReader.readEntry();

        StzMap item = ShpUtil.convertOne(record, attrs, dbaseFileReader.getHeader());
        currentReadCount++;
        return item;
    }
}
