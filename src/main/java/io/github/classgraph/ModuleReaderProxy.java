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
 * Copyright (c) 2019 Luke Hutchison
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
package io.github.classgraph;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.ByteBuffer;
import java.util.List;
import nonapi.io.github.classgraph.reflection.ReflectionUtils;

/**
 * A ModuleReader proxy, written using reflection to preserve backwards compatibility with JDK 7 and 8.
 */
public class ModuleReaderProxy implements Closeable {

    /**
     * The module reader.
     */
    private final AutoCloseable moduleReader;

    /**
     * Class<Collector> collectorClass = Class.forName("java.util.stream.Collector");
     */
    private static Class<?> collectorClass;

    /**
     * Collector<Object, ?, List<Object>> collectorsToList = Collectors.toList();
     */
    private static Object collectorsToList;

    private ReflectionUtils reflectionUtils;

    /**
     * Constructor.
     *
     * @param moduleRef
     *            the module ref
     * @throws IOException
     *             If an I/O exception occurs.
     */
    ModuleReaderProxy(final ModuleRef moduleRef) throws IOException {
        try {
            reflectionUtils = moduleRef.reflectionUtils;
            if (collectorClass == null || collectorsToList == null) {
                collectorClass = reflectionUtils.classForNameOrNull("java.util.stream.Collector");
                final Class<?> collectorsClass = reflectionUtils.classForNameOrNull("java.util.stream.Collectors");
                if (collectorsClass != null) {
                    collectorsToList = reflectionUtils.invokeStaticMethod(/* throwException = */
                    true, collectorsClass, "toList");
                }
            }
            moduleReader = (AutoCloseable) reflectionUtils.invokeMethod(/* throwException = */
            true, moduleRef.getReference(), "open");
            if (moduleReader == null) {
                throw new IllegalArgumentException("moduleReference.open() should not return null");
            }
        } catch (final SecurityException e) {
            throw new IOException("Could not open module " + moduleRef.getName(), e);
        }
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> list() throws SecurityException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public InputStream open(final String path) throws SecurityException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ByteBuffer read(final String path) throws SecurityException, OutOfMemoryError {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void release(final ByteBuffer byteBuffer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public URI find(final String path) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
