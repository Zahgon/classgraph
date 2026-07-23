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

import java.io.File;
import java.io.IOError;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import io.github.classgraph.Scanner.ClasspathEntryWorkUnit;
import nonapi.io.github.classgraph.classloaderhandler.ClassLoaderHandlerRegistry;
import nonapi.io.github.classgraph.concurrency.SingletonMap.NewInstanceException;
import nonapi.io.github.classgraph.concurrency.SingletonMap.NullSingletonException;
import nonapi.io.github.classgraph.concurrency.WorkQueue;
import nonapi.io.github.classgraph.fastzipfilereader.FastZipEntry;
import nonapi.io.github.classgraph.fastzipfilereader.LogicalZipFile;
import nonapi.io.github.classgraph.fastzipfilereader.NestedJarHandler;
import nonapi.io.github.classgraph.fastzipfilereader.ZipFileSlice;
import nonapi.io.github.classgraph.fileslice.reader.ClassfileReader;
import nonapi.io.github.classgraph.scanspec.ScanSpec;
import nonapi.io.github.classgraph.scanspec.ScanSpec.ScanSpecPathMatch;
import nonapi.io.github.classgraph.utils.FastPathResolver;
import nonapi.io.github.classgraph.utils.FileUtils;
import nonapi.io.github.classgraph.utils.JarUtils;
import nonapi.io.github.classgraph.utils.LogNode;
import nonapi.io.github.classgraph.utils.URLPathEncoder;
import nonapi.io.github.classgraph.utils.VersionFinder;

/**
 * A zip/jarfile classpath element.
 */
class ClasspathElementZip extends ClasspathElement {

    /**
     * The {@link String} representation of the path string, {@link URL}, {@link URI}, or {@link Path} for this
     * zipfile.
     */
    private final String rawPath;

    /**
     * The logical zipfile for this classpath element.
     */
    LogicalZipFile logicalZipFile;

    /**
     * The normalized path of the jarfile, "!/"-separated if nested, excluding any package root.
     */
    private String zipFilePath;

    /**
     * A map from relative path to {@link Resource} for non-rejected zip entries.
     */
    private final ConcurrentHashMap<String, Resource> relativePathToResource = new ConcurrentHashMap<>();

    /**
     * A list of all automatic package root prefixes found as prefixes of paths within this zipfile.
     */
    private final Set<String> strippedAutomaticPackageRootPrefixes = new HashSet<>();

    /**
     * The nested jar handler.
     */
    private final NestedJarHandler nestedJarHandler;

    /**
     * The name of the module from the {@code Automatic-Module-Name} manifest attribute, if one is present in the
     * root of the classpath element.
     */
    String moduleNameFromManifestFile;

    /**
     * The automatic module name, derived from the jarfile filename.
     */
    private String derivedAutomaticModuleName;

    /**
     * A jarfile classpath element.
     *
     * @param workUnit
     *            the work unit
     * @param nestedJarHandler
     *            the nested jar handler
     * @param scanSpec
     *            the scan spec
     */
    ClasspathElementZip(final ClasspathEntryWorkUnit workUnit, final NestedJarHandler nestedJarHandler, final ScanSpec scanSpec) {
        super(workUnit, scanSpec);
        final Object rawPathObj = workUnit.classpathEntryObj;
        // Convert the raw path object (Path, URL, or URI) to a string.
        // Any required URL/URI parsing are done in NestedJarHandler.
        String rawPath = null;
        if (rawPathObj instanceof Path) {
            // Path.toString does not include URI scheme => turn into a URI so that toString works
            try {
                rawPath = ((Path) rawPathObj).toUri().toString();
            } catch (final IOError | SecurityException e) {
                // Fall through
            }
        }
        if (rawPath == null) {
            rawPath = rawPathObj.toString();
        }
        this.rawPath = rawPath;
        // May change when open() is called
        this.zipFilePath = rawPath;
        this.nestedJarHandler = nestedJarHandler;
    }

    /* (non-Javadoc)
     * @see io.github.classgraph.ClasspathElement#open(
     * nonapi.io.github.classgraph.concurrency.WorkQueue, nonapi.io.github.classgraph.utils.LogNode)
     */
    @Override
    void open(final WorkQueue<ClasspathEntryWorkUnit> workQueue, final LogNode log) throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Create a new {@link Resource} object for a resource or classfile discovered while scanning paths.
     *
     * @param zipEntry
     *            the zip entry
     * @param pathRelativeToPackageRoot
     *            the path relative to package root
     * @return the resource
     */
    private Resource newResource(final FastZipEntry zipEntry, final String pathRelativeToPackageRoot) {
        return new Resource(this, zipEntry.uncompressedSize) {

            /**
             * True if the resource is open.
             */
            private final AtomicBoolean isOpen = new AtomicBoolean();

            @Override
            public String getPath() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public String getPathRelativeToClasspathElement() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public long getLastModified() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public Set<PosixFilePermission> getPosixFilePermissions() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            protected void checkCanOpen() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            ClassfileReader openClassfile() throws IOException {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public InputStream open() throws IOException {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public ByteBuffer read() throws IOException {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public byte[] load() throws IOException {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public void close() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        };
    }

    @Override
    Resource getResource(final String relativePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    void scanPaths(final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getModuleName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    String getZipFilePath() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see io.github.classgraph.ClasspathElement#getURI()
     */
    @Override
    URI getURI() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    List<URI> getAllURIs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    File getFile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(final Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
