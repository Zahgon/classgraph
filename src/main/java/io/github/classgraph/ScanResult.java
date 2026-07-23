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
import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.ref.WeakReference;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import nonapi.io.github.classgraph.classpath.ClasspathFinder;
import nonapi.io.github.classgraph.concurrency.AutoCloseableExecutorService;
import nonapi.io.github.classgraph.fastzipfilereader.NestedJarHandler;
import nonapi.io.github.classgraph.json.JSONDeserializer;
import nonapi.io.github.classgraph.json.JSONSerializer;
import nonapi.io.github.classgraph.reflection.ReflectionUtils;
import nonapi.io.github.classgraph.scanspec.AcceptReject;
import nonapi.io.github.classgraph.scanspec.ScanSpec;
import nonapi.io.github.classgraph.utils.Assert;
import nonapi.io.github.classgraph.utils.CollectionUtils;
import nonapi.io.github.classgraph.utils.FileUtils;
import nonapi.io.github.classgraph.utils.JarUtils;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * The result of a scan. You should assign a ScanResult in a try-with-resources block, or manually close it when you
 * have finished with the result of a scan.
 */
public final class ScanResult implements Closeable {

    /**
     * The order of raw classpath elements.
     */
    private List<String> rawClasspathEltOrderStrs;

    /**
     * The order of classpath elements, after inner jars have been extracted to temporary files, etc.
     */
    private List<ClasspathElement> classpathOrder;

    /**
     * A list of all files that were found in accepted packages.
     */
    private ResourceList allAcceptedResourcesCached;

    /**
     * The number of times {@link #getResourcesWithPath(String)} has been called.
     */
    private final AtomicInteger getResourcesWithPathCallCount = new AtomicInteger();

    /**
     * The map from path (relative to package root) to a list of {@link Resource} elements with the matching path.
     */
    private Map<String, ResourceList> pathToAcceptedResourcesCached;

    /**
     * The map from class name to {@link ClassInfo}.
     */
    Map<String, ClassInfo> classNameToClassInfo;

    /**
     * The map from package name to {@link PackageInfo}.
     */
    private Map<String, PackageInfo> packageNameToPackageInfo;

    /**
     * The map from class name to {@link ClassInfo}.
     */
    private Map<String, ModuleInfo> moduleNameToModuleInfo;

    /**
     * The file, directory and jarfile resources timestamped during a scan, along with their timestamp at the time
     * of the scan. For jarfiles, the timestamp represents the timestamp of all files within the jar. May be null,
     * if this ScanResult object is the result of a call to ClassGraph#getUniqueClasspathElementsAsync().
     */
    private Map<File, Long> fileToLastModified;

    /**
     * If true, this {@link ScanResult} was produced by {@link ScanResult#fromJSON(String)}.
     */
    private boolean isObtainedFromDeserialization;

    /**
     * A custom ClassLoader that can load classes found during the scan.
     */
    private ClassGraphClassLoader classGraphClassLoader;

    /**
     * The {@link ClasspathFinder}.
     */
    ClasspathFinder classpathFinder;

    /**
     * The nested jar handler instance.
     */
    private NestedJarHandler nestedJarHandler;

    /**
     * The scan spec.
     */
    ScanSpec scanSpec;

    /**
     * If true, this ScanResult has already been closed.
     */
    private final AtomicBoolean closed = new AtomicBoolean(false);

    protected ReflectionUtils reflectionUtils;

    /**
     * The toplevel log.
     */
    private final LogNode topLevelLog;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * The {@link WeakReference} for this ScanResult.
     */
    private final WeakReference<ScanResult> weakReference;

    /**
     * The set of WeakReferences to non-closed ScanResult objects. Uses WeakReferences so that garbage collection is
     * not blocked. (Bug #233)
     */
    private static Set<WeakReference<ScanResult>> nonClosedWeakReferences = Collections.newSetFromMap(new ConcurrentHashMap<WeakReference<ScanResult>, Boolean>());

    /**
     * If true, ScanResult#staticInit() has been run.
     */
    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    // -------------------------------------------------------------------------------------------------------------
    /**
     * The current serialization format.
     */
    private static final String CURRENT_SERIALIZATION_FORMAT = "10";

    /**
     * A class to hold a serialized ScanResult along with the ScanSpec that was used to scan.
     */
    private static class SerializationFormat {

        /**
         * The serialization format.
         */
        public String format;

        /**
         * The scan spec.
         */
        public ScanSpec scanSpec;

        /**
         * The classpath, as a list of URL strings.
         */
        public List<String> classpath;

        /**
         * The list of all {@link ClassInfo} objects.
         */
        public List<ClassInfo> classInfo;

        /**
         * The list of all {@link PackageInfo} objects.
         */
        public List<PackageInfo> packageInfo;

        /**
         * The list of all {@link ModuleInfo} objects.
         */
        public List<ModuleInfo> moduleInfo;

        /**
         * Constructor.
         */
        @SuppressWarnings("unused")
        public SerializationFormat() {
            // Empty
        }

        /**
         * Constructor.
         *
         * @param serializationFormatStr
         *            the serialization format string
         * @param scanSpec
         *            the scan spec
         * @param classInfo
         *            the list of all {@link ClassInfo} objects
         * @param packageInfo
         *            the list of all {@link PackageInfo} objects
         * @param moduleInfo
         *            the list of all {@link ModuleInfo} objects
         * @param classpath
         *            the classpath as a list of URL strings
         */
        public SerializationFormat(final String serializationFormatStr, final ScanSpec scanSpec, final List<ClassInfo> classInfo, final List<PackageInfo> packageInfo, final List<ModuleInfo> moduleInfo, final List<String> classpath) {
            this.format = serializationFormatStr;
            this.scanSpec = scanSpec;
            this.classpath = classpath;
            this.classInfo = classInfo;
            this.packageInfo = packageInfo;
            this.moduleInfo = moduleInfo;
        }
    }

    // -------------------------------------------------------------------------------------------------------------
    // Shutdown hook init code
    static void init(final ReflectionUtils reflectionUtils) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Constructor
    /**
     * The result of a scan. Make sure you call complete() after calling the constructor.
     *
     * @param scanSpec
     *            the scan spec
     * @param classpathOrder
     *            the classpath order
     * @param rawClasspathEltOrderStrs
     *            the raw classpath element order
     * @param classpathFinder
     *            the {@link ClasspathFinder}
     * @param classNameToClassInfo
     *            a map from class name to class info
     * @param packageNameToPackageInfo
     *            a map from package name to package info
     * @param moduleNameToModuleInfo
     *            a map from module name to module info
     * @param fileToLastModified
     *            a map from file to last modified time
     * @param nestedJarHandler
     *            the nested jar handler
     * @param topLevelLog
     *            the toplevel log
     */
    ScanResult(final ScanSpec scanSpec, final List<ClasspathElement> classpathOrder, final List<String> rawClasspathEltOrderStrs, final ClasspathFinder classpathFinder, final Map<String, ClassInfo> classNameToClassInfo, final Map<String, PackageInfo> packageNameToPackageInfo, final Map<String, ModuleInfo> moduleNameToModuleInfo, final Map<File, Long> fileToLastModified, final NestedJarHandler nestedJarHandler, final LogNode topLevelLog) {
        this.scanSpec = scanSpec;
        this.rawClasspathEltOrderStrs = rawClasspathEltOrderStrs;
        this.classpathOrder = classpathOrder;
        this.classpathFinder = classpathFinder;
        this.fileToLastModified = fileToLastModified;
        this.classNameToClassInfo = classNameToClassInfo;
        this.packageNameToPackageInfo = packageNameToPackageInfo;
        this.moduleNameToModuleInfo = moduleNameToModuleInfo;
        this.nestedJarHandler = nestedJarHandler;
        this.reflectionUtils = nestedJarHandler.reflectionUtils;
        this.topLevelLog = topLevelLog;
        if (classNameToClassInfo != null) {
            indexResourcesAndClassInfo(topLevelLog);
        }
        if (classNameToClassInfo != null) {
            // Handle @Repeatable annotations
            final Set<String> allRepeatableAnnotationNames = new HashSet<>();
            for (final ClassInfo classInfo : classNameToClassInfo.values()) {
                if (classInfo.isAnnotation() && classInfo.annotationInfo != null) {
                    final AnnotationInfo repeatableMetaAnnotation = classInfo.annotationInfo.get("java.lang.annotation.Repeatable");
                    if (repeatableMetaAnnotation != null) {
                        final AnnotationParameterValueList vals = repeatableMetaAnnotation.getParameterValues();
                        if (!vals.isEmpty()) {
                            final Object val = vals.getValue("value");
                            if (val instanceof AnnotationClassRef) {
                                final AnnotationClassRef classRef = (AnnotationClassRef) val;
                                final String repeatableAnnotationName = classRef.getName();
                                if (repeatableAnnotationName != null) {
                                    allRepeatableAnnotationNames.add(repeatableAnnotationName);
                                }
                            }
                        }
                    }
                }
            }
            if (!allRepeatableAnnotationNames.isEmpty()) {
                for (final ClassInfo classInfo : classNameToClassInfo.values()) {
                    classInfo.handleRepeatableAnnotations(allRepeatableAnnotationNames);
                }
            }
        }
        // Define a new ClassLoader that can load the classes found during the scan
        this.classGraphClassLoader = new ClassGraphClassLoader(this);
        // Provide the shutdown hook with a weak reference to this ScanResult
        this.weakReference = new WeakReference<>(this);
        nonClosedWeakReferences.add(this.weakReference);
    }

    /**
     * Index {@link Resource} and {@link ClassInfo} objects.
     *
     * @param log
     *            the log
     */
    private void indexResourcesAndClassInfo(final LogNode log) {
        // Add backrefs from Info objects back to this ScanResult
        final Collection<ClassInfo> allClassInfo = classNameToClassInfo.values();
        for (final ClassInfo classInfo : allClassInfo) {
            classInfo.setScanResult(this);
        }
        // If inter-class dependencies are enabled, create placeholder ClassInfo objects
        // for any referenced
        // classes that were not scanned
        if (scanSpec.enableInterClassDependencies) {
            for (final ClassInfo ci : new ArrayList<>(classNameToClassInfo.values())) {
                final Set<ClassInfo> refdClassesFiltered = new HashSet<>();
                for (final ClassInfo refdClassInfo : ci.findReferencedClassInfo(log)) {
                    // Don't add self-references, or references to Object
                    if (refdClassInfo != null && !ci.equals(refdClassInfo) && !refdClassInfo.getName().equals("java.lang.Object") && // Only add class to result if it is accepted, or external classes are enabled
                    (!refdClassInfo.isExternalClass() || scanSpec.enableExternalClasses)) {
                        refdClassInfo.setScanResult(this);
                        refdClassesFiltered.add(refdClassInfo);
                    }
                }
                ci.setReferencedClasses(new ClassInfoList(refdClassesFiltered, /* sortByName = */
                true));
            }
        }
        if (scanSpec.enableClassInfo) {
            for (final PackageInfo pkgInfo : packageNameToPackageInfo.values()) {
                pkgInfo.setScanResult(this);
            }
            for (final ModuleInfo moduleInfo : moduleNameToModuleInfo.values()) {
                moduleInfo.setScanResult(this);
            }
        }
    }

    // -------------------------------------------------------------------------------------------------------------
    // Classpath / module path
    public List<File> getClasspathFiles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getClasspath() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<URI> getClasspathURIs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<URL> getClasspathURLs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ModuleRef> getModules() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ModulePathInfo getModulePathInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Resources
    public ResourceList getAllResources() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, ResourceList> getAllResourcesAsMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResourceList getResourcesWithPath(final String resourcePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResourceList getResourcesWithPathIgnoringAccept(final String resourcePath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #getResourcesWithPathIgnoringAccept(String)} instead.
     *
     * @param resourcePath
     *            A complete resource path, relative to the classpath entry package root.
     * @return A list of all resources found in any classpath element, <i>whether in accepted packages or not (as
     *         long as the resource is not rejected)</i>, that have the given path, relative to the package root of
     *         the classpath element. May match several resources, up to one per classpath element.
     * @deprecated Use {@link #getResourcesWithPathIgnoringAccept(String)} instead.
     */
    @Deprecated
    public ResourceList getResourcesWithPathIgnoringWhitelist(final String resourcePath) {
        return getResourcesWithPathIgnoringAccept(resourcePath);
    }

    public ResourceList getResourcesWithLeafName(final String leafName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResourceList getResourcesWithExtension(final String extension) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResourceList getResourcesMatchingPattern(final Pattern pattern) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ResourceList getResourcesMatchingWildcard(final String wildcardString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Modules
    public ModuleInfo getModuleInfo(final String moduleName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ModuleInfoList getModuleInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Packages
    public PackageInfo getPackageInfo(final String packageName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PackageInfoList getPackageInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Class dependencies
    public Map<ClassInfo, ClassInfoList> getClassDependencyMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<ClassInfo, ClassInfoList> getReverseClassDependencyMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Classes
    public ClassInfo getClassInfo(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAllClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAllEnums() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAllRecords() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, ClassInfo> getAllClassesAsMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAllStandardClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getSubclasses(final Class<?> superclass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getSubclasses(final String superclassName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getSuperclasses(final String subclassName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getSuperclasses(final Class<?> subclass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithMethodAnnotation(final Class<? extends Annotation> methodAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithMethodAnnotation(final String methodAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithMethodParameterAnnotation(final Class<? extends Annotation> methodParameterAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithMethodParameterAnnotation(final String methodParameterAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithFieldAnnotation(final Class<? extends Annotation> fieldAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithFieldAnnotation(final String fieldAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Interfaces
    public ClassInfoList getAllInterfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getInterfaces(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getInterfaces(final Class<?> classRef) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesImplementing(final Class<?> interfaceClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesImplementing(final String interfaceName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Annotations
    public ClassInfoList getAllAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAllInterfacesAndAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithAnnotation(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unchecked")
    public ClassInfoList getClassesWithAllAnnotations(final Class<? extends Annotation>... annotations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("unchecked")
    public ClassInfoList getClassesWithAnyAnnotation(final Class<? extends Annotation>... annotations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithAnnotation(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithAllAnnotations(final String... annotationNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithAnyAnnotation(final String... annotationNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAnnotationsOnClass(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Classpath modification tests
    public boolean classpathContentsModifiedSinceScan() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long classpathContentsLastModifiedTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Classloading
    ClassLoader[] getClassLoaderOrderRespectingParentDelegation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Class<?> loadClass(final String className, final boolean returnNullIfClassNotFound) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public <T> Class<T> loadClass(final String className, final Class<T> superclassOrInterfaceType, final boolean returnNullIfClassNotFound) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Serialization / deserialization
    @SuppressWarnings("null")
    public static ScanResult fromJSON(final String json) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJSON(final int indentWidth) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJSON() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isObtainedFromDeserialization() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public void close() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isClosed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void closeAll() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
