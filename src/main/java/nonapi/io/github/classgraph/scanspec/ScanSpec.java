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
package nonapi.io.github.classgraph.scanspec;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.classgraph.ClassGraph.ClasspathElementFilter;
import io.github.classgraph.ClassGraph.ClasspathElementURLFilter;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ModulePathInfo;
import io.github.classgraph.ScanResult;
import nonapi.io.github.classgraph.scanspec.AcceptReject.AcceptRejectLeafname;
import nonapi.io.github.classgraph.scanspec.AcceptReject.AcceptRejectPrefix;
import nonapi.io.github.classgraph.scanspec.AcceptReject.AcceptRejectWholeString;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * The scanning specification.
 */
public class ScanSpec {

    /**
     * Package accept/reject criteria (with separator '.').
     */
    public AcceptRejectWholeString packageAcceptReject = new AcceptRejectWholeString('.');

    /**
     * Package prefix accept/reject criteria, for recursive scanning (with separator '.', ending in '.').
     */
    public AcceptRejectPrefix packagePrefixAcceptReject = new AcceptRejectPrefix('.');

    /**
     * Path accept/reject criteria (with separator '/').
     */
    public AcceptRejectWholeString pathAcceptReject = new AcceptRejectWholeString('/');

    /**
     * Path prefix accept/reject criteria, for recursive scanning (with separator '/', ending in '/').
     */
    public AcceptRejectPrefix pathPrefixAcceptReject = new AcceptRejectPrefix('/');

    /**
     * Class accept/reject criteria (fully-qualified class names, with separator '.').
     */
    public AcceptRejectWholeString classAcceptReject = new AcceptRejectWholeString('.');

    /**
     * Classfile accept/reject criteria (path to classfiles, with separator '/', ending in ".class").
     */
    public AcceptRejectWholeString classfilePathAcceptReject = new AcceptRejectWholeString('/');

    /**
     * Package containing accept/reject criteriaed classes (with separator '.').
     */
    public AcceptRejectWholeString classPackageAcceptReject = new AcceptRejectWholeString('.');

    /**
     * Path to accept/reject criteriaed classes (with separator '/').
     */
    public AcceptRejectWholeString classPackagePathAcceptReject = new AcceptRejectWholeString('/');

    /**
     * Module accept/reject criteria (with separator '.').
     */
    public AcceptRejectWholeString moduleAcceptReject = new AcceptRejectWholeString('.');

    /**
     * Jar accept/reject criteria (leafname only, ending in ".jar").
     */
    public AcceptRejectLeafname jarAcceptReject = new AcceptRejectLeafname('/');

    /**
     * Classpath element resource path accept/reject criteria.
     */
    public //
    AcceptRejectWholeString //
    classpathElementResourcePathAcceptReject = new AcceptRejectWholeString('/');

    /**
     * lib/ext jar accept/reject criteria (leafname only, ending in ".jar").
     */
    public AcceptRejectLeafname libOrExtJarAcceptReject = new AcceptRejectLeafname('/');

    // -------------------------------------------------------------------------------------------------------------
    /**
     * If true, scan jarfiles.
     */
    public boolean scanJars = true;

    /**
     * If true, scan nested jarfiles (jarfiles within jarfiles).
     */
    public boolean scanNestedJars = true;

    /**
     * If true, scan directories.
     */
    public boolean scanDirs = true;

    /**
     * If true, scan modules.
     */
    public boolean scanModules = true;

    /**
     * If true, scan classfile bytecodes, producing {@link ClassInfo} objects.
     */
    public boolean enableClassInfo;

    /**
     * If true, enables the saving of field info during the scan. This information can be obtained using
     * {@link ClassInfo#getFieldInfo()}. By default, field info is not scanned, for efficiency.
     */
    public boolean enableFieldInfo;

    /**
     * If true, enables the saving of method info during the scan. This information can be obtained using
     * {@link ClassInfo#getMethodInfo()}. By default, method info is not scanned, for efficiency.
     */
    public boolean enableMethodInfo;

    /**
     * If true, enables the saving of annotation info (for class, field, method or method parameter annotations)
     * during the scan. This information can be obtained using {@link ClassInfo#getAnnotationInfo()} etc. By
     * default, annotation info is not scanned, for efficiency.
     */
    public boolean enableAnnotationInfo;

    /**
     * Enable the storing of constant initializer values for static final fields in ClassInfo objects.
     */
    public boolean enableStaticFinalFieldConstantInitializerValues;

    /**
     * If true, enables the determination of inter-class dependencies.
     */
    public boolean enableInterClassDependencies;

    /**
     * If true, allow external classes (classes outside of accepted packages) to be returned in the ScanResult, if
     * they are directly referred to by an accepted class, as a superclass, implemented interface or annotation.
     * Disabled by default.
     */
    public boolean enableExternalClasses;

    /**
     * If true, system jarfiles (rt.jar) and system packages and modules (java.*, jre.*, etc.) should be scanned .
     */
    public boolean enableSystemJarsAndModules;

    /**
     * If true, ignore class visibility. If false, classes must be public to be scanned.
     */
    public boolean ignoreClassVisibility;

    /**
     * If true, ignore field visibility. If false, fields must be public to be scanned.
     */
    public boolean ignoreFieldVisibility;

    /**
     * If true, ignore method visibility. If false, methods must be public to be scanned.
     */
    public boolean ignoreMethodVisibility;

    /**
     * If true, don't scan runtime-invisible annotations (only scan annotations with RetentionPolicy.RUNTIME).
     */
    public boolean disableRuntimeInvisibleAnnotations;

    /**
     * If true, when classes have superclasses, implemented interfaces or annotations that are external classes,
     * those classes are also scanned. (Even though this slows down scanning a bit, there is no API for disabling
     * this currently, since disabling it can lead to problems -- see #261.)
     */
    public boolean extendScanningUpwardsToExternalClasses = true;

    /**
     * URL schemes that are allowed in classpath elements (not counting the optional "jar:" prefix and/or "file:",
     * which are automatically allowed).
     */
    public Set<String> allowedURLSchemes;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * If non-null, specifies manually-added classloaders that should be searched after the context classloader(s).
     */
    public transient List<ClassLoader> addedClassLoaders;

    /**
     * If non-null, this list of ClassLoaders will be searched instead of the visible/context ClassLoader(s). In
     * particular, this causes ClassGraph to ignore the java.class.path system property.
     */
    public transient List<ClassLoader> overrideClassLoaders;

    /**
     * If non-null, specifies manually-added ModuleLayers that should be searched after the visible ModuleLayers.
     */
    public transient List<Object> addedModuleLayers;

    /**
     * If non-null, this list of ModuleLayers will be searched instead of the visible ModuleLayers.
     */
    public transient List<Object> overrideModuleLayers;

    /**
     * If non-null, specifies a list of classpath elements (String, {@link URL} or {@link URI} to use to override
     * the default classpath.
     */
    public List<Object> overrideClasspath;

    /**
     * If non-null, a list of filter operations to apply to classpath elements.
     */
    public transient List<Object> classpathElementFilters;

    /**
     * Whether to initialize classes when loading them.
     */
    public boolean initializeLoadedClasses;

    /**
     * If true, nested jarfiles (jarfiles within jarfiles) that are extracted during scanning are removed from their
     * temporary directory (e.g. /tmp/ClassGraph-8JX2u4w) after the scan has completed. If false, temporary files
     * are removed by the {@link ScanResult} finalizer, or on JVM exit.
     */
    public boolean removeTemporaryFilesAfterScan;

    /**
     * If true, do not fetch paths from parent classloaders.
     */
    public boolean ignoreParentClassLoaders;

    /**
     * If true, do not scan module layers that are the parent of other module layers.
     */
    public boolean ignoreParentModuleLayers;

    /**
     * Commandline module path parameters.
     */
    public ModulePathInfo modulePathInfo = new ModulePathInfo();

    // -------------------------------------------------------------------------------------------------------------
    /**
     * The maximum size of an inner (nested) jar that has been deflated (i.e. compressed, not stored) within an
     * outer jar, before it has to be spilled to disk rather than stored in a RAM-backed {@link ByteBuffer} when it
     * is deflated, in order for the inner jar's entries to be read. (Note that this situation of having to deflate
     * a nested jar to RAM or disk in order to read it is rare, because normally adding a jarfile to another jarfile
     * will store the inner jar, rather than deflate it, because deflating a jarfile does not usually produce any
     * further compression gains. If an inner jar is stored, not deflated, then its zip entries can be read directly
     * using ClassGraph's own zipfile central directory parser, which can use file slicing to extract entries
     * directly from stored nested jars.)
     *
     * <p>
     * This is also the maximum size of a jar downloaded from an {@code http://} or {@code https://} classpath
     * {@link URL} to RAM. Once this many bytes have been read from the {@link URL}'s {@link InputStream}, then the
     * RAM contents are spilled over to a temporary file on disk, and the rest of the content is downloaded to the
     * temporary file. (This is also rare, because normally there are no {@code http://} or {@code https://}
     * classpath entries.)
     *
     * <p>
     * Default: 64MB (i.e. writing to disk is avoided wherever possible). Setting a lower max RAM size value will
     * decrease ClassGraph's memory usage if either of the above rare situations occurs.
     */
    public int maxBufferedJarRAMSize = 64 * 1024 * 1024;

    /**
     * If true, use a {@link MappedByteBuffer} rather than the {@link FileChannel} API to access file content.
     */
    public boolean enableMemoryMapping;

    /**
     * If true, all multi-release versions of a resource are found.
     */
    public boolean enableMultiReleaseVersions;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Constructor for deserialization.
     */
    public ScanSpec() {
        // Intentionally empty
    }

    // -------------------------------------------------------------------------------------------------------------
    public void sortPrefixes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public void addClasspathOverride(final Object overrideClasspathElement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void filterClasspathElements(final Object filterLambda) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addClassLoader(final ClassLoader classLoader) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void enableURLScheme(final String scheme) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void overrideClassLoaders(final ClassLoader... overrideClassLoaders) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Return true if the argument is a ModuleLayer or a subclass of ModuleLayer.
     *
     * @param moduleLayer
     *            the module layer
     * @return true if the argument is a ModuleLayer or a subclass of ModuleLayer.
     */
    private static boolean isModuleLayer(final Object moduleLayer) {
        if (moduleLayer == null) {
            throw new IllegalArgumentException("ModuleLayer references must not be null");
        }
        for (Class<?> currClass = moduleLayer.getClass(); currClass != null; currClass = currClass.getSuperclass()) {
            if (currClass.getName().equals("java.lang.ModuleLayer")) {
                return true;
            }
        }
        return false;
    }

    public void addModuleLayer(final Object moduleLayer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void overrideModuleLayers(final Object... overrideModuleLayers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Whether a path is a descendant of a rejected path, or an ancestor or descendant of an accepted path.
     */
    public enum ScanSpecPathMatch {

        /**
         * Path starts with (or is) a rejected path prefix.
         */
        HAS_REJECTED_PATH_PREFIX,
        /**
         * Path starts with an accepted path prefix.
         */
        HAS_ACCEPTED_PATH_PREFIX,
        /**
         * Path is accepted.
         */
        AT_ACCEPTED_PATH,
        /**
         * Path is an ancestor of an accepted path.
         */
        ANCESTOR_OF_ACCEPTED_PATH,
        /**
         * Path is the package of a specifically-accepted class.
         */
        AT_ACCEPTED_CLASS_PACKAGE,
        /**
         * Path is not accepted and not rejected.
         */
        NOT_WITHIN_ACCEPTED_PATH
    }

    public ScanSpecPathMatch dirAcceptMatchStatus(final String relativePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean classfileIsSpecificallyAccepted(final String relativePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean classOrPackageIsRejected(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public void log(final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
