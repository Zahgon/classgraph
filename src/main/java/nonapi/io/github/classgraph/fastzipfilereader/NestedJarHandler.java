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
package nonapi.io.github.classgraph.fastzipfilereader;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;
import io.github.classgraph.ModuleReaderProxy;
import io.github.classgraph.ModuleRef;
import io.github.classgraph.ScanResult;
import nonapi.io.github.classgraph.concurrency.InterruptionChecker;
import nonapi.io.github.classgraph.concurrency.SingletonMap;
import nonapi.io.github.classgraph.fileslice.ArraySlice;
import nonapi.io.github.classgraph.fileslice.FileSlice;
import nonapi.io.github.classgraph.fileslice.Slice;
import nonapi.io.github.classgraph.recycler.Recycler;
import nonapi.io.github.classgraph.recycler.Resettable;
import nonapi.io.github.classgraph.reflection.ReflectionUtils;
import nonapi.io.github.classgraph.scanspec.ScanSpec;
import nonapi.io.github.classgraph.utils.FastPathResolver;
import nonapi.io.github.classgraph.utils.FileUtils;
import nonapi.io.github.classgraph.utils.JarUtils;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * Open and read jarfiles, which may be nested within other jarfiles.
 */
public class NestedJarHandler {

    /**
     * The {@link ScanSpec}.
     */
    public final ScanSpec scanSpec;

    public ReflectionUtils reflectionUtils;

    /**
     * A singleton map from a zipfile's {@link File} to the {@link PhysicalZipFile} for that file, used to ensure
     * that the {@link RandomAccessFile} and {@link FileChannel} for any given zipfile is opened only once.
     */
    private SingletonMap<File, PhysicalZipFile, IOException> //
    canonicalFileToPhysicalZipFileMap = new SingletonMap<File, PhysicalZipFile, IOException>() {

        @Override
        public PhysicalZipFile newInstance(final File canonicalFile, final LogNode log) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    /**
     * A singleton map from a {@link FastZipEntry} to the {@link ZipFileSlice} wrapping either the zip entry data,
     * if the entry is stored, or a ByteBuffer, if the zip entry was inflated to memory, or a physical file on disk
     * if the zip entry was inflated to a temporary file.
     */
    private SingletonMap<FastZipEntry, ZipFileSlice, IOException> //
    fastZipEntryToZipFileSliceMap = new SingletonMap<FastZipEntry, ZipFileSlice, IOException>() {

        @Override
        public ZipFileSlice newInstance(final FastZipEntry childZipEntry, final LogNode log) throws IOException, InterruptedException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    /**
     * A singleton map from a {@link ZipFileSlice} to the {@link LogicalZipFile} for that slice.
     */
    private SingletonMap<ZipFileSlice, LogicalZipFile, IOException> //
    zipFileSliceToLogicalZipFileMap = new SingletonMap<ZipFileSlice, LogicalZipFile, IOException>() {

        @Override
        public LogicalZipFile newInstance(final ZipFileSlice zipFileSlice, final LogNode log) throws IOException, InterruptedException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    /**
     * A singleton map from nested jarfile path to a tuple of the logical zipfile for the path, and the package root
     * within the logical zipfile.
     */
    public SingletonMap<String, Entry<LogicalZipFile, String>, IOException> //
    //
    nestedPathToLogicalZipFileAndPackageRootMap = new SingletonMap<String, Entry<LogicalZipFile, String>, IOException>() {

        @Override
        public Entry<LogicalZipFile, String> newInstance(final String nestedJarPathRaw, final LogNode log) throws IOException, InterruptedException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    /**
     * A singleton map from a {@link ModuleRef} to a {@link ModuleReaderProxy} recycler for the module.
     */
    public SingletonMap<ModuleRef, Recycler<ModuleReaderProxy, IOException>, IOException> //
    //
    moduleRefToModuleReaderProxyRecyclerMap = new SingletonMap<ModuleRef, Recycler<ModuleReaderProxy, IOException>, IOException>() {

        @Override
        public Recycler<ModuleReaderProxy, IOException> newInstance(final ModuleRef moduleRef, final LogNode ignored) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    /**
     * A recycler for {@link Inflater} instances.
     */
    private Recycler<RecyclableInflater, RuntimeException> //
    inflaterRecycler = new Recycler<RecyclableInflater, RuntimeException>() {

        @Override
        public RecyclableInflater newInstance() throws RuntimeException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    };

    /**
     * {@link FileSlice} instances that are currently open.
     */
    private Set<Slice> openSlices = Collections.newSetFromMap(new ConcurrentHashMap<Slice, Boolean>());

    /**
     * Any temporary files created while scanning.
     */
    private Set<File> tempFiles = Collections.newSetFromMap(new ConcurrentHashMap<File, Boolean>());

    /**
     * The separator between random temp filename part and leafname.
     */
    public static final String TEMP_FILENAME_LEAF_SEPARATOR = "---";

    /**
     * True if {@link #close(LogNode)} has been called.
     */
    private final AtomicBoolean closed = new AtomicBoolean(false);

    /**
     * The interruption checker.
     */
    public InterruptionChecker interruptionChecker;

    /**
     * The default size of a file buffer.
     */
    private static final int DEFAULT_BUFFER_SIZE = 16384;

    /**
     * The maximum initial buffer size.
     */
    private static final int MAX_INITIAL_BUFFER_SIZE = 16 * 1024 * 1024;

    /**
     * HTTP(S) timeout, ms.
     */
    private static final int HTTP_TIMEOUT = 5000;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * A handler for nested jars.
     *
     * @param scanSpec
     *            The {@link ScanSpec}.
     * @param interruptionChecker
     *            the interruption checker
     */
    public NestedJarHandler(final ScanSpec scanSpec, final InterruptionChecker interruptionChecker, final ReflectionUtils reflectionUtils) {
        this.scanSpec = scanSpec;
        this.interruptionChecker = interruptionChecker;
        this.reflectionUtils = reflectionUtils;
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Get the leafname of a path.
     *
     * @param path
     *            the path
     * @return the string
     */
    private static String leafname(final String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }

    /**
     * Sanitize filename.
     *
     * @param filename
     *            the filename
     * @return the sanitized filename
     */
    private String sanitizeFilename(final String filename) {
        return filename.replace('/', '_').replace('\\', '_').replace(':', '_').replace('?', '_').replace('&', '_').replace('=', '_').replace(' ', '_');
    }

    public File makeTempFile(final String filePathBase, final boolean onlyUseLeafname) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void removeTempFile(final File tempFile) throws IOException, SecurityException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void markSliceAsOpen(final Slice slice) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void markSliceAsClosed(final Slice slice) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Download a jar from a URL to a temporary file, or to a ByteBuffer if the temporary directory is not writeable
     * or full. The downloaded jar is returned wrapped in a {@link PhysicalZipFile} instance.
     *
     * @param jarURL
     *            the jar URL
     * @param log
     *            the log
     * @return the temporary file or {@link ByteBuffer} the jar was downloaded to, wrapped in a
     *         {@link PhysicalZipFile} instance.
     * @throws IOException
     *             If the jar could not be downloaded, or the jar URL is malformed.
     * @throws InterruptedException
     *             if the thread was interrupted
     * @throws IllegalArgumentException
     *             If the temp dir is not writeable, or has insufficient space to download the jar. (This is thrown
     *             as a separate exception from IOException, so that the case of an unwriteable temp dir can be
     *             handled separately, by downloading the jar to a ByteBuffer in RAM.)
     */
    private PhysicalZipFile downloadJarFromURL(final String jarURL, final LogNode log) throws IOException, InterruptedException {
        URL url = null;
        try {
            url = new URL(jarURL);
        } catch (final MalformedURLException e1) {
            try {
                url = new URI(jarURL).toURL();
            } catch (final MalformedURLException | IllegalArgumentException | URISyntaxException e2) {
                throw new IOException("Could not parse URL: " + jarURL);
            }
        }
        final String scheme = url.getProtocol();
        if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) {
            // Check if this URL is backed by a filesystem -- if it is, don't download a
            // copy of the file
            // over the URL; instead, access the filesystem directly
            try {
                final Path path = Paths.get(url.toURI());
                // Fails with FileSystemNotFoundException if filesystem not registered for URL
                final FileSystem fs = path.getFileSystem();
                if (log != null) {
                    log.log("URL " + jarURL + " is backed by filesystem " + fs.getClass().getName());
                }
                // Wrap Path in PhysicalZipFile and return it
                return new PhysicalZipFile(path, this, log);
            } catch (final IllegalArgumentException | SecurityException | URISyntaxException e) {
                throw new IOException("Could not convert URL to URI (" + e + "): " + url);
            } catch (final FileSystemNotFoundException e) {
                // Not a custom filesystem
            }
        }
        try (final CloseableUrlConnection urlConn = new CloseableUrlConnection(url)) {
            long contentLengthHint = -1L;
            urlConn.conn.setConnectTimeout(HTTP_TIMEOUT);
            urlConn.conn.connect();
            if (urlConn.httpConn != null) {
                // Get content length from HTTP headers, if available
                if (urlConn.httpConn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    throw new IOException("Got response code " + urlConn.httpConn.getResponseCode() + " for URL " + url);
                }
            } else if (url.getProtocol().equalsIgnoreCase("file")) {
                // We ended up with a "file:" URL, which can happen as a result of a custom URL
                // scheme that
                // rewrites its URLs into "file:" URLs (see Issue400.java).
                try {
                    // If this is a "file:" URL, get the file from the URL and return it as a new
                    // PhysicalZipFile
                    // (this avoids going through an InputStream). Throws IOException if the file
                    // cannot be read.
                    final File file = Paths.get(url.toURI()).toFile();
                    return new PhysicalZipFile(file, this, log);
                } catch (final Exception e) {
                    // Fall through -- unknown URL type
                }
            }
            // Try to read content length hint
            contentLengthHint = urlConn.conn.getContentLengthLong();
            if (contentLengthHint < -1L) {
                contentLengthHint = -1L;
            }
            // Fetch content from URL
            final LogNode subLog = log == null ? null : log.log("Downloading jar from URL " + jarURL);
            try (InputStream inputStream = urlConn.conn.getInputStream()) {
                // Fetch the jar contents from the URL's InputStream. If it doesn't fit in RAM,
                // spill over to disk.
                final PhysicalZipFile physicalZipFile = new PhysicalZipFile(inputStream, contentLengthHint, jarURL, this, subLog);
                if (subLog != null) {
                    subLog.addElapsedTime();
                    subLog.log("***** Note that it is time-consuming to scan jars at non-\"file:\" URLs, " + "the URL must be opened (possibly after an http(s) fetch) for every scan, " + "and the same URL must also be separately opened by the ClassLoader *****");
                }
                return physicalZipFile;
            } catch (final MalformedURLException e) {
                throw new IOException("Malformed URL: " + jarURL);
            }
        }
    }

    private static class CloseableUrlConnection implements AutoCloseable {

        public final URLConnection conn;

        public final HttpURLConnection httpConn;

        public CloseableUrlConnection(final URL url) throws IOException {
            conn = url.openConnection();
            httpConn = conn instanceof HttpURLConnection ? (HttpURLConnection) conn : null;
        }

        @Override
        public void close() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Wrapper class that allows an {@link Inflater} instance to be reset for reuse and then recycled by a
     * {@link Recycler}.
     */
    private static class RecyclableInflater implements Resettable, AutoCloseable {

        /**
         * Create a new {@link Inflater} instance with the "nowrap" option (which is needed for zipfile entries).
         */
        private final Inflater inflater = new Inflater(/* nowrap = */
        true);

        public Inflater getInflater() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void reset() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void close() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public InputStream openInflaterInputStream(final InputStream rawInputStream) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public Slice readAllBytesWithSpilloverToDisk(final InputStream inputStream, final String tempFileBaseName, final long inputStreamLengthHint, final LogNode log) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Spill an {@link InputStream} to disk if the stream is too large to fit in RAM.
     *
     * @param inputStream
     *            The {@link InputStream}.
     * @param tempFileBaseName
     *            The stem to base the temporary filename on.
     * @param buf
     *            The first buffer to write to the beginning of the file, or null if none.
     * @param overflowBuf
     *            The second buffer to write to the beginning of the file, or null if none. (Should have same
     *            nullity as buf.)
     * @param log
     *            The log.
     * @return the file slice
     * @throws IOException
     *             If anything went wrong creating or writing to the temp file.
     */
    private FileSlice spillToDisk(final InputStream inputStream, final String tempFileBaseName, final byte[] buf, final byte[] overflowBuf, final LogNode log) throws IOException {
        // Create temp file
        File tempFile;
        try {
            tempFile = makeTempFile(tempFileBaseName, /* onlyUseLeafname = */
            true);
        } catch (final IOException e) {
            throw new IOException("Could not create temporary file: " + e.getMessage());
        }
        if (log != null) {
            log.log("Could not fit InputStream content into max RAM buffer size, saving to temporary file: " + tempFileBaseName + " -> " + tempFile);
        }
        // Copy everything read so far and the rest of the InputStream to the temporary
        // file
        try (OutputStream outputStream = new BufferedOutputStream(new FileOutputStream(tempFile))) {
            // Write already-read buffered bytes to temp file, if anything was read
            if (buf != null) {
                outputStream.write(buf);
                outputStream.write(overflowBuf);
            }
            // Copy the rest of the InputStream to the file
            final byte[] copyBuf = new byte[8192];
            for (int bytesRead; (bytesRead = inputStream.read(copyBuf, 0, copyBuf.length)) > 0; ) {
                outputStream.write(copyBuf, 0, bytesRead);
            }
        }
        // Return a new FileSlice for the temporary file
        return new FileSlice(tempFile, this, log);
    }

    public static byte[] readAllBytesAsArray(final InputStream inputStream, final long uncompressedLengthHint) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public void close(final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * System.runFinalization() -- deprecated in JDK 18, so accessed by reflection.
     */
    private static Method runFinalizationMethod;

    public void runFinalizationMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void closeDirectByteBuffer(final ByteBuffer backingByteBuffer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
