package it.tic.stz.geo.batch.config.reader;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.file.MultiResourceItemReader;
import org.springframework.core.io.Resource;
import org.springframework.batch.infrastructure.item.file.ResourceAwareItemReaderItemStream;

import java.io.IOException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;

public class StableMultiResourceItemReader<T> extends MultiResourceItemReader<T> {
    private static final String MANIFEST_KEY = "flatfileMultiReader.manifest";
    private boolean exhausted;
    private final ArrayList<String> manifest = new ArrayList<>();

    public StableMultiResourceItemReader(Resource[] resources, ResourceAwareItemReaderItemStream<? extends T> delegate) throws IOException {
        super(delegate);
        Resource[] sorted = resources.clone();
        Arrays.sort(sorted, Comparator.comparing(Resource::getDescription));
        for (Resource resource : sorted) {
            manifest.add(resource.getURI() + "|" + resource.contentLength() + "|" + resource.lastModified());
        }
    }

    @Override
    public void open(ExecutionContext context) throws ItemStreamException {
        if (context.containsKey(MANIFEST_KEY) && !manifest.equals(context.get(MANIFEST_KEY))) {
            throw new ItemStreamException("재시작 대상 파일 목록·크기·수정 시간이 변경되었습니다.");
        }
        exhausted = context.getInt(getExecutionContextKey("resourceIndex"), -1) == manifest.size();
        if (!exhausted) super.open(context);
        context.put(MANIFEST_KEY, manifest);
    }
    @Override
    public T read() throws Exception {
        return exhausted ? null : super.read();
    }

    @Override
    public void update(ExecutionContext context) throws ItemStreamException {
        if (!exhausted) super.update(context);
    }

    @Override
    public void close() throws ItemStreamException {
        if (!exhausted) super.close();
    }
}
