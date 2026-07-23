/*
 * This file is part of ClassGraph.
 *
 * Author: Luke Hutchison (luke.hutch@gmail.com)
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

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import nonapi.io.github.classgraph.utils.CollectionUtils;

/**
 * An AutoCloseable list of AutoCloseable {@link Resource} objects.
 */
public class ResourceList extends PotentiallyUnmodifiableList<Resource> implements AutoCloseable {

    /**
     * serialVersionUID.
     */
    static final long serialVersionUID = 1L;

    /**
     * An unmodifiable empty {@link ResourceList}.
     */
    static final ResourceList EMPTY_LIST = new ResourceList();

    static {
        EMPTY_LIST.makeUnmodifiable();
    }

    public static ResourceList emptyList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Create a new modifiable empty list of {@link Resource} objects.
     */
    public ResourceList() {
        super();
    }

    /**
     * Create a new modifiable empty list of {@link Resource} objects, given a size hint.
     *
     * @param sizeHint
     *            the size hint
     */
    public ResourceList(final int sizeHint) {
        super(sizeHint);
    }

    /**
     * Create a new modifiable empty {@link ResourceList}, given an initial collection of {@link Resource} objects.
     *
     * @param resourceCollection
     *            the collection of {@link Resource} objects.
     */
    public ResourceList(final Collection<Resource> resourceCollection) {
        super(resourceCollection);
    }

    public ResourceList get(final String resourcePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public List<String> getPaths() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getPathsRelativeToClasspathElement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<URL> getURLs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<URI> getURIs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Returns true if a Resource has a path ending in ".class".
     */
    private static final ResourceFilter CLASSFILE_FILTER = new ResourceFilter() {

        @Override
        public boolean accept(final Resource resource) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    public ResourceList classFilesOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResourceList nonClassFilesOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public Map<String, ResourceList> asMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Entry<String, ResourceList>> findDuplicatePaths() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Filter a {@link ResourceList} using a predicate mapping a {@link Resource} object to a boolean, producing
     * another {@link ResourceList} for all items in the list for which the predicate is true.
     */
    @FunctionalInterface
    public interface ResourceFilter {

        /**
         * Whether or not to allow a {@link Resource} list item through the filter.
         *
         * @param resource
         *            The {@link Resource} item to filter.
         * @return Whether or not to allow the item through the filter. If true, the item is copied to the output
         *         list; if false, it is excluded.
         */
        boolean accept(Resource resource);
    }

    public ResourceList filter(final ResourceFilter filter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * A {@link FunctionalInterface} for consuming the contents of a {@link Resource} as a byte array.
     */
    @FunctionalInterface
    public interface ByteArrayConsumer {

        /**
         * Consume the complete content of a {@link Resource} as a byte array.
         *
         * @param resource
         *            The {@link Resource} used to load the byte array.
         * @param byteArray
         *            The complete content of the resource.
         */
        void accept(final Resource resource, final byte[] byteArray);
    }

    /**
     * A {@link FunctionalInterface} for consuming the contents of a {@link Resource} as a byte array, throwing
     * {@link IOException} to the caller if an IO exception occurs.
     */
    @FunctionalInterface
    public interface ByteArrayConsumerThrowsIOException {

        /**
         * Consume the complete content of a {@link Resource} as a byte array, possibly throwing
         * {@link IOException}.
         *
         * @param resource
         *            The {@link Resource} used to load the byte array.
         * @param byteArray
         *            The complete content of the resource.
         * @throws IOException
         *             if an IO exception occurs.
         */
        void accept(final Resource resource, final byte[] byteArray) throws IOException;
    }

    /**
     * Fetch the content of each {@link Resource} in this {@link ResourceList} as a byte array, pass the byte array
     * to the given {@link ByteArrayConsumer}, then close the underlying InputStream or release the underlying
     * ByteBuffer by calling {@link Resource#close()}.
     *
     * @param byteArrayConsumer
     *            The {@link ByteArrayConsumer}.
     * @param ignoreIOExceptions
     *            if true, any {@link IOException} thrown while trying to load any of the resources will be silently
     *            ignored.
     * @throws IllegalArgumentException
     *             if ignoreExceptions is false, and an {@link IOException} is thrown while trying to load any of
     *             the resources.
     * @deprecated Use {@link #forEachByteArrayIgnoringIOException(ByteArrayConsumer)} or
     *             {@link #forEachByteArrayThrowingIOException(ByteArrayConsumerThrowsIOException)} instead.
     */
    @Deprecated
    public void forEachByteArray(final ByteArrayConsumer byteArrayConsumer, final boolean ignoreIOExceptions) {
        for (final Resource resource : this) {
            try (final Resource resourceToClose = resource) {
                byteArrayConsumer.accept(resourceToClose, resourceToClose.load());
            } catch (final IOException e) {
                if (!ignoreIOExceptions) {
                    throw new IllegalArgumentException("Could not load resource " + resource, e);
                }
            }
        }
    }

    /**
     * Fetch the content of each {@link Resource} in this {@link ResourceList} as a byte array, pass the byte array
     * to the given {@link ByteArrayConsumer}, then close the underlying InputStream or release the underlying
     * ByteBuffer by calling {@link Resource#close()}.
     *
     * @param byteArrayConsumer
     *            The {@link ByteArrayConsumer}.
     * @throws IllegalArgumentException
     *             if an {@link IOException} is thrown while trying to load any of the resources.
     * @deprecated Use {@link #forEachByteArrayThrowingIOException(ByteArrayConsumerThrowsIOException)} instead.
     */
    @Deprecated
    public void forEachByteArray(final ByteArrayConsumer byteArrayConsumer) {
        forEachByteArray(byteArrayConsumer, false);
    }

    public void forEachByteArrayIgnoringIOException(final ByteArrayConsumer byteArrayConsumer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void forEachByteArrayThrowingIOException(final ByteArrayConsumerThrowsIOException byteArrayConsumerThrowsIOException) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * A {@link FunctionalInterface} for consuming the contents of a {@link Resource} as an {@link InputStream}.
     */
    @FunctionalInterface
    public interface InputStreamConsumer {

        /**
         * Consume a {@link Resource} as an {@link InputStream}.
         *
         * @param resource
         *            The {@link Resource} used to open the {@link InputStream}.
         * @param inputStream
         *            The {@link InputStream} opened on the resource.
         */
        void accept(final Resource resource, final InputStream inputStream);
    }

    /**
     * A {@link FunctionalInterface} for consuming the contents of a {@link Resource} as an {@link InputStream},
     * throwing {@link IOException} to the caller if an IO exception occurs.
     */
    @FunctionalInterface
    public interface InputStreamConsumerThrowsIOException {

        /**
         * Consume the complete content of a {@link Resource} as a byte array, possibly throwing
         * {@link IOException}.
         *
         * @param resource
         *            The {@link Resource} used to load the byte array.
         * @param inputStream
         *            The {@link InputStream} opened on the resource.
         * @throws IOException
         *             if an IO exception occurs.
         */
        void accept(final Resource resource, final InputStream inputStream) throws IOException;
    }

    /**
     * Fetch an {@link InputStream} for each {@link Resource} in this {@link ResourceList}, pass the
     * {@link InputStream} to the given {@link InputStreamConsumer}, then close the {@link InputStream} after the
     * {@link InputStreamConsumer} returns, by calling {@link Resource#close()} for each {@link Resource}.
     *
     * @param inputStreamConsumer
     *            The {@link InputStreamConsumer}.
     * @param ignoreIOExceptions
     *            if true, any {@link IOException} thrown while trying to load any of the resources will be silently
     *            ignored.
     * @throws IllegalArgumentException
     *             if ignoreExceptions is false, and an {@link IOException} is thrown while trying to open any of
     *             the resources.
     * @deprecated Use {@link #forEachInputStreamIgnoringIOException(InputStreamConsumer)} or
     *             {@link #forEachInputStreamThrowingIOException(InputStreamConsumerThrowsIOException)} instead.
     */
    @Deprecated
    public void forEachInputStream(final InputStreamConsumer inputStreamConsumer, final boolean ignoreIOExceptions) {
        for (final Resource resource : this) {
            try (final Resource resourceToClose = resource) {
                inputStreamConsumer.accept(resourceToClose, resourceToClose.open());
            } catch (final IOException e) {
                if (!ignoreIOExceptions) {
                    throw new IllegalArgumentException("Could not load resource " + resource, e);
                }
            }
        }
    }

    /**
     * Fetch an {@link InputStream} for each {@link Resource} in this {@link ResourceList}, pass the
     * {@link InputStream} to the given {@link InputStreamConsumer}, then close the {@link InputStream} after the
     * {@link InputStreamConsumer} returns, by calling {@link Resource#close()} for each {@link Resource}.
     *
     * @param inputStreamConsumer
     *            The {@link InputStreamConsumer}.
     * @throws IllegalArgumentException
     *             an {@link IOException} is thrown while trying to open any of the resources.
     * @deprecated Use {@link #forEachInputStreamThrowingIOException(InputStreamConsumerThrowsIOException)} instead.
     */
    @Deprecated
    public void forEachInputStream(final InputStreamConsumer inputStreamConsumer) {
        forEachInputStream(inputStreamConsumer, false);
    }

    public void forEachInputStreamIgnoringIOException(final InputStreamConsumer inputStreamConsumer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void forEachInputStreamThrowingIOException(final InputStreamConsumerThrowsIOException inputStreamConsumerThrowsIOException) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * A {@link FunctionalInterface} for consuming the contents of a {@link Resource} as a {@link ByteBuffer}.
     */
    @FunctionalInterface
    public interface ByteBufferConsumer {

        /**
         * Consume a {@link Resource} as a {@link ByteBuffer}, possibly throwing {@link IOException}.
         *
         * @param resource
         *            The {@link Resource} whose content is reflected in the {@link ByteBuffer}.
         * @param byteBuffer
         *            The {@link ByteBuffer} mapped to the resource.
         */
        void accept(final Resource resource, final ByteBuffer byteBuffer);
    }

    /**
     * A {@link FunctionalInterface} for consuming the contents of a {@link Resource} as a {@link ByteBuffer},
     * throwing {@link IOException} to the caller if an IO exception occurs.
     */
    @FunctionalInterface
    public interface ByteBufferConsumerThrowsIOException {

        /**
         * Consume the complete content of a {@link Resource} as a byte array.
         *
         * @param resource
         *            The {@link Resource} used to load the byte array, possibly throwing {@link IOException}.
         * @param byteBuffer
         *            The {@link ByteBuffer} mapped to the resource.
         * @throws IOException
         *             if an IO exception occurs.
         */
        void accept(final Resource resource, final ByteBuffer byteBuffer) throws IOException;
    }

    /**
     * Read each {@link Resource} in this {@link ResourceList} as a {@link ByteBuffer}, pass the {@link ByteBuffer}
     * to the given {@link InputStreamConsumer}, then release the {@link ByteBuffer} after the
     * {@link ByteBufferConsumer} returns, by calling {@link Resource#close()} for each {@link Resource}.
     *
     * @param byteBufferConsumer
     *            The {@link ByteBufferConsumer}.
     * @param ignoreIOExceptions
     *            if true, any {@link IOException} thrown while trying to load any of the resources will be silently
     *            ignored.
     * @throws IllegalArgumentException
     *             if ignoreExceptions is false, and an {@link IOException} is thrown while trying to load any of
     *             the resources.
     * @deprecated Use {@link #forEachByteBufferIgnoringIOException(ByteBufferConsumer)} or
     *             {@link #forEachByteBufferThrowingIOException(ByteBufferConsumerThrowsIOException)} instead.
     */
    @Deprecated
    public void forEachByteBuffer(final ByteBufferConsumer byteBufferConsumer, final boolean ignoreIOExceptions) {
        for (final Resource resource : this) {
            try (final Resource resourceToClose = resource) {
                byteBufferConsumer.accept(resourceToClose, resourceToClose.read());
            } catch (final IOException e) {
                if (!ignoreIOExceptions) {
                    throw new IllegalArgumentException("Could not load resource " + resource, e);
                }
            }
        }
    }

    /**
     * Read each {@link Resource} in this {@link ResourceList} as a {@link ByteBuffer}, pass the {@link ByteBuffer}
     * to the given {@link InputStreamConsumer}, then release the {@link ByteBuffer} after the
     * {@link ByteBufferConsumer} returns, by calling {@link Resource#close()} for each {@link Resource}.
     *
     * @param byteBufferConsumer
     *            The {@link ByteBufferConsumer}.
     * @throws IllegalArgumentException
     *             if an {@link IOException} is thrown while trying to load any of the resources.
     * @deprecated Use {@link #forEachByteBufferThrowingIOException(ByteBufferConsumerThrowsIOException)} instead.
     */
    @Deprecated
    public void forEachByteBuffer(final ByteBufferConsumer byteBufferConsumer) {
        forEachByteBuffer(byteBufferConsumer, false);
    }

    public void forEachByteBufferIgnoringIOException(final ByteBufferConsumer byteBufferConsumer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void forEachByteBufferThrowingIOException(final ByteBufferConsumerThrowsIOException byteBufferConsumerThrowsIOException) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public void close() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
