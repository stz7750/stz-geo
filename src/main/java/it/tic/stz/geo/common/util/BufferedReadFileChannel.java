package it.tic.stz.geo.common.util;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.*;
import java.util.Objects;

final class BufferedReadFileChannel extends FileChannel {
    private final FileChannel delegate;
    private final ByteBuffer buffer;
    private long bufferOffset;
    private long position;

    BufferedReadFileChannel(FileChannel delegate, int bufferSize) throws IOException {
        this.delegate = delegate;
        this.buffer = ByteBuffer.allocate(bufferSize);
        this.buffer.limit(0);
        this.position = delegate.position();
    }

    private void checkOpen() throws ClosedChannelException {
        if (!isOpen()) {
            throw new ClosedChannelException();
        }
    }

    @Override
    public synchronized int read(ByteBuffer destination) throws IOException {
        checkOpen();
        if (!destination.hasRemaining()) {
            return 0;
        }
        if (position < bufferOffset || position >= bufferOffset + buffer.limit()) {
            buffer.clear();
            bufferOffset = position;
            int read = delegate.read(buffer, position);
            buffer.flip();
            if (read <= 0) {
                return read;
            }
        }
        int offset = Math.toIntExact(position - bufferOffset);
        int count = Math.min(destination.remaining(), buffer.limit() - offset);
        destination.put(buffer.slice(offset, count));
        position += count;
        return count;
    }

    @Override
    public synchronized long read(ByteBuffer[] destinations, int offset, int length) throws IOException {
        Objects.checkFromIndexSize(offset, length, destinations.length);
        checkOpen();
        long total = 0;
        for (int i = offset; i < offset + length; i++) {
            while (destinations[i].hasRemaining()) {
                int count = read(destinations[i]);
                if (count <= 0) {
                    return total == 0 ? count : total;
                }
                total += count;
            }
        }
        return total;
    }

    @Override
    public int read(ByteBuffer destination, long offset) throws IOException {
        checkOpen();
        return delegate.read(destination, offset);
    }

    @Override
    public synchronized long position() throws IOException {
        checkOpen();
        return position;
    }

    @Override
    public synchronized FileChannel position(long newPosition) throws IOException {
        checkOpen();
        if (newPosition < 0) {
            throw new IllegalArgumentException("position must not be negative");
        }
        position = newPosition;
        return this;
    }

    @Override
    public long size() throws IOException {
        checkOpen();
        return delegate.size();
    }

    @Override
    public long transferTo(long position, long count, WritableByteChannel target) throws IOException {
        checkOpen();
        return delegate.transferTo(position, count, target);
    }

    @Override
    public MappedByteBuffer map(MapMode mode, long position, long size) throws IOException {
        checkOpen();
        if (mode != MapMode.READ_ONLY) {
            throw new NonWritableChannelException();
        }
        return delegate.map(mode, position, size);
    }

    @Override
    public void force(boolean metadata) throws IOException {
        checkOpen();
        delegate.force(metadata);
    }

    @Override
    public FileLock lock(long position, long size, boolean shared) throws IOException {
        checkOpen();
        return delegate.lock(position, size, shared);
    }

    @Override
    public FileLock tryLock(long position, long size, boolean shared) throws IOException {
        checkOpen();
        return delegate.tryLock(position, size, shared);
    }

    @Override
    public int write(ByteBuffer source) throws IOException {
        checkOpen();
        throw new NonWritableChannelException();
    }

    @Override
    public int write(ByteBuffer source, long position) throws IOException {
        checkOpen();
        throw new NonWritableChannelException();
    }

    @Override
    public long write(ByteBuffer[] sources, int offset, int length) throws IOException {
        checkOpen();
        throw new NonWritableChannelException();
    }

    @Override
    public FileChannel truncate(long size) throws IOException {
        checkOpen();
        throw new NonWritableChannelException();
    }

    @Override
    public long transferFrom(ReadableByteChannel source, long position, long count) throws IOException {
        checkOpen();
        throw new NonWritableChannelException();
    }

    @Override
    protected void implCloseChannel() throws IOException {
        delegate.close();
    }
}
