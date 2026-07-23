/*
 * This file is part of ClassGraph.
 *
 * Author: Luke Hutchison
 *
 * Hosted at: https://github.com/classgraph/classgraph
 *
 * --
 *
 * The MIT License (MIT)
 *
 * Copyright (c) 2020 Luke Hutchison
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated
 * documentation files (the "Software"), to deal in the Software without restriction, including without
 * limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so, subject to the following
 * conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or substantial
 * portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT
 * LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO
 * EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
 * AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE
 * OR OTHER DEALINGS IN THE SOFTWARE.
 */
package nonapi.io.github.classgraph.fileslice.reader;

import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import nonapi.io.github.classgraph.utils.StringUtils;

/**
 * {@link RandomAccessReader} for a {@link File}. Reads in <b>little endian</b> order, as required by the zipfile
 * format.
 */
public class RandomAccessFileChannelReader implements RandomAccessReader {

    /**
     * The file channel.
     */
    private final FileChannel fileChannel;

    /**
     * The slice start pos.
     */
    private final long sliceStartPos;

    /**
     * The slice length.
     */
    private final long sliceLength;

    /**
     * The reusable byte buffer.
     */
    private ByteBuffer reusableByteBuffer;

    /**
     * The scratch arr.
     */
    private final byte[] scratchArr = new byte[8];

    /**
     * The scratch byte buf.
     */
    private final ByteBuffer scratchByteBuf = ByteBuffer.wrap(scratchArr);

    /**
     * The utf 8 bytes.
     */
    private byte[] utf8Bytes;

    /**
     * Constructor.
     *
     * @param fileChannel
     *            the file channel
     * @param sliceStartPos
     *            the slice start pos
     * @param sliceLength
     *            the slice length
     */
    public RandomAccessFileChannelReader(final FileChannel fileChannel, final long sliceStartPos, final long sliceLength) {
        this.fileChannel = fileChannel;
        this.sliceStartPos = sliceStartPos;
        this.sliceLength = sliceLength;
    }

    @Override
    public int read(final long srcOffset, final ByteBuffer dstBuf, final int dstBufStart, final int numBytes) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int read(final long srcOffset, final byte[] dstArr, final int dstArrStart, final int numBytes) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public byte readByte(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int readUnsignedByte(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public short readShort(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int readUnsignedShort(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int readInt(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public long readUnsignedInt(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public long readLong(final long offset) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String readString(final long offset, final int numBytes, final boolean replaceSlashWithDot, final boolean stripLSemicolon) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String readString(final long offset, final int numBytes) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
