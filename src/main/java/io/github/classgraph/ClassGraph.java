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
import java.io.InputStream;
import java.lang.reflect.AccessibleObject;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.regex.Pattern;
import nonapi.io.github.classgraph.classpath.SystemJarFinder;
import nonapi.io.github.classgraph.concurrency.AutoCloseableExecutorService;
import nonapi.io.github.classgraph.concurrency.InterruptionChecker;
import nonapi.io.github.classgraph.reflection.ReflectionUtils;
import nonapi.io.github.classgraph.scanspec.AcceptReject;
import nonapi.io.github.classgraph.scanspec.ScanSpec;
import nonapi.io.github.classgraph.utils.JarUtils;
import nonapi.io.github.classgraph.utils.LogNode;
import nonapi.io.github.classgraph.utils.VersionFinder;

/**
 * Uber-fast, ultra-lightweight Java classpath and module path scanner. Scans classfiles in the classpath and/or
 * module path by parsing the classfile binary format directly rather than by using reflection.
 *
 * <p>
 * Documentation: <a href= "https://github.com/classgraph/classgraph/wiki">
 * https://github.com/classgraph/classgraph/wiki</a>
 */
public class ClassGraph {

    /**
     * The scanning specification.
     */
    ScanSpec scanSpec = new ScanSpec();

    /**
     * The default number of worker threads to use while scanning. This number gave the best results on a relatively
     * modern laptop with SSD, while scanning a large classpath.
     */
    static final int DEFAULT_NUM_WORKER_THREADS = Math.max(// Always scan with at least 2 threads
    //
    2, (int) Math.ceil(// Num IO threads (top out at 4, since most I/O devices won't scale better than this)
    Math.min(4.0, Runtime.getRuntime().availableProcessors() * 0.75) + // Num scanning threads (higher than available processors, because some threads can be blocked)
    Runtime.getRuntime().availableProcessors() * //
    1.25));

    /**
     * Method to use to attempt to circumvent encapsulation in JDK 16+, in order to get access to a classloader's
     * private classpath.
     */
    public static enum CircumventEncapsulationMethod {

        /**
         * Use the reflection API and {@link AccessibleObject#setAccessible(boolean)} to try to gain access to
         * private classpath fields or methods in order to determine the classpath.
         */
        NONE,
        /**
         * Use the <a href="https://github.com/toolfactory/narcissus">Narcissus</a> library to try to gain access to
         * private classloader fields or methods in order to determine the classpath.
         */
        NARCISSUS
    }

    /**
     * If you are running on JDK 16+, the JDK enforces strong encapsulation, and ClassGraph may be unable to read
     * the classpath from your classloader if the classloader does not make the classpath available via a public
     * method or field.
     *
     * <p>
     * To enable a workaround to this, set this static field to {@link CircumventEncapsulationMethod#NARCISSUS}
     * before interacting with ClassGraph in any other way, and also include the
     * <a href="https://github.com/toolfactory/narcissus">Narcissus</a> library on the classpath or module path.
     *
     * <p>
     * Narcissus uses JNI to circumvent encapsulation and field/method access controls. Narcissus employs a native
     * code library, and is currently only compiled for Linux x86/x64, Windows x86/x64, and Mac OS X x64 bit.
     */
    public static CircumventEncapsulationMethod CIRCUMVENT_ENCAPSULATION = CircumventEncapsulationMethod.NONE;

    private final ReflectionUtils reflectionUtils;

    /**
     * If non-null, log while scanning.
     */
    private LogNode topLevelLog;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Construct a ClassGraph instance.
     */
    public ClassGraph() {
        reflectionUtils = new ReflectionUtils();
        // Initialize ScanResult, if this is the first call to ClassGraph constructor
        ScanResult.init(reflectionUtils);
    }

    public static String getVersion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph verbose() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph verbose(final boolean verbose) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph enableAllInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableClassInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph ignoreClassVisibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableMethodInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph ignoreMethodVisibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableFieldInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph ignoreFieldVisibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableStaticFinalFieldConstantInitializerValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableAnnotationInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableInterClassDependencies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph disableRuntimeInvisibleAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph disableJarScanning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph disableNestedJarScanning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph disableDirScanning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph disableModuleScanning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph enableExternalClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph initializeLoadedClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph removeTemporaryFilesAfterScan() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph overrideClasspath(final String overrideClasspath) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph overrideClasspath(final Iterable<?> overrideClasspathElements) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph overrideClasspath(final Object... overrideClasspathElements) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Add a classpath element filter. The includeClasspathElement method should return true if the path string
     * passed to it is a path you want to scan.
     */
    @FunctionalInterface
    public interface ClasspathElementFilter {

        /**
         * Whether or not to include a given classpath element in the scan.
         *
         * @param classpathElementPathStr
         *            The path string of a classpath element, normalized so that the path separator is '/'. This
         *            will usually be a file path, but could be a URL, or it could be a path for a nested jar, where
         *            the paths are separated using '!', in Java convention. "jar:" and/or "file:" will have been
         *            stripped from the beginning, if they were present in the classpath.
         * @return true if the path string passed is a path you want to scan.
         */
        boolean includeClasspathElement(String classpathElementPathStr);
    }

    /**
     * Add a classpath element URL filter. The includeClasspathElement method should return true if the {@link URL}
     * passed to it corresponds to a classpath element that you want to scan.
     */
    @FunctionalInterface
    public interface ClasspathElementURLFilter {

        /**
         * Whether or not to include a given classpath element in the scan.
         *
         * @param classpathElementURL
         *            The {@link URL} of a classpath element.
         * @return true if you want to scan the {@link URL}.
         */
        boolean includeClasspathElement(URL classpathElementURL);
    }

    public ClassGraph filterClasspathElements(final ClasspathElementFilter classpathElementFilter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph filterClasspathElementsByURL(final ClasspathElementURLFilter classpathElementURLFilter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph addClassLoader(final ClassLoader classLoader) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph overrideClassLoaders(final ClassLoader... overrideClassLoaders) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph ignoreParentClassLoaders() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph addModuleLayer(final Object moduleLayer) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph overrideModuleLayers(final Object... overrideModuleLayers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph ignoreParentModuleLayers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph acceptPackages(final String... packageNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptPackages(String...)} instead.
     *
     * @param packageNames
     *            The fully-qualified names of packages to scan (using '.' as a separator). May include a glob
     *            wildcard ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptPackages(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistPackages(final String... packageNames) {
        return acceptPackages(packageNames);
    }

    public ClassGraph acceptPaths(final String... paths) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptPaths(String...)} instead.
     *
     * @param paths
     *            The paths to scan, relative to the package root of the classpath element (with '/' as a
     *            separator). May include a glob wildcard ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptPaths(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistPaths(final String... paths) {
        return acceptPaths(paths);
    }

    public ClassGraph acceptPackagesNonRecursive(final String... packageNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptPackagesNonRecursive(String...)} instead.
     *
     * @param packageNames
     *            The fully-qualified names of packages to scan (with '.' as a separator). May not include a glob
     *            wildcard ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptPackagesNonRecursive(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistPackagesNonRecursive(final String... packageNames) {
        return acceptPackagesNonRecursive(packageNames);
    }

    public ClassGraph acceptPathsNonRecursive(final String... paths) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptPathsNonRecursive(String...)} instead.
     *
     * @param paths
     *            The paths to scan, relative to the package root of the classpath element (with '/' as a
     *            separator). May not include a glob wildcard ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptPathsNonRecursive(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistPathsNonRecursive(final String... paths) {
        return acceptPathsNonRecursive(paths);
    }

    public ClassGraph rejectPackages(final String... packageNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectPackages(String...)} instead.
     *
     * @param packageNames
     *            The fully-qualified names of packages to reject (with '.' as a separator). May include a glob
     *            wildcard ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectPackages(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistPackages(final String... packageNames) {
        return rejectPackages(packageNames);
    }

    public ClassGraph rejectPaths(final String... paths) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectPaths(String...)} instead.
     *
     * @param paths
     *            The paths to reject (with '/' as a separator). May include a glob wildcard ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectPaths(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistPaths(final String... paths) {
        return rejectPaths(paths);
    }

    public ClassGraph acceptClasses(final String... classNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptClasses(String...)} instead.
     *
     * @param classNames
     *            The fully-qualified names of classes to scan (using '.' as a separator).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptClasses(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistClasses(final String... classNames) {
        return acceptClasses(classNames);
    }

    public ClassGraph rejectClasses(final String... classNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectClasses(String...)} instead.
     *
     * @param classNames
     *            The fully-qualified names of classes to reject (using '.' as a separator).
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectClasses(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistClasses(final String... classNames) {
        return rejectClasses(classNames);
    }

    public ClassGraph acceptJars(final String... jarLeafNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptJars(String...)} instead.
     *
     * @param jarLeafNames
     *            The leafnames of the jars that should be scanned (e.g. {@code "mylib.jar"}). May contain a
     *            wildcard glob ({@code "mylib-*.jar"}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptJars(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistJars(final String... jarLeafNames) {
        return acceptJars(jarLeafNames);
    }

    public ClassGraph rejectJars(final String... jarLeafNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectJars(String...)} instead.
     *
     * @param jarLeafNames
     *            The leafnames of the jars that should be scanned (e.g. {@code "badlib.jar"}). May contain a
     *            wildcard glob ({@code "badlib-*.jar"}).
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectJars(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistJars(final String... jarLeafNames) {
        return rejectJars(jarLeafNames);
    }

    /**
     * Add lib or ext jars to accept or reject.
     *
     * @param accept
     *            if true, add to accept, otherwise add to reject.
     * @param jarLeafNames
     *            the jar leaf names to accept
     */
    private void acceptOrRejectLibOrExtJars(final boolean accept, final String... jarLeafNames) {
        if (jarLeafNames.length == 0) {
            // If no jar leafnames are given, accept or reject all lib or ext jars
            for (final String libOrExtJar : SystemJarFinder.getJreLibOrExtJars()) {
                acceptOrRejectLibOrExtJars(accept, JarUtils.leafName(libOrExtJar));
            }
        } else {
            for (final String jarLeafName : jarLeafNames) {
                final String leafName = JarUtils.leafName(jarLeafName);
                if (!leafName.equals(jarLeafName)) {
                    throw new IllegalArgumentException("Can only " + (accept ? "accept" : "reject") + " jars by leafname: " + jarLeafName);
                }
                if (jarLeafName.contains("*")) {
                    // Compare wildcarded pattern against all jars in lib and ext dirs
                    final Pattern pattern = AcceptReject.globToPattern(jarLeafName, /* simpleGlob = */
                    true);
                    boolean found = false;
                    for (final String libOrExtJarPath : SystemJarFinder.getJreLibOrExtJars()) {
                        final String libOrExtJarLeafName = JarUtils.leafName(libOrExtJarPath);
                        if (pattern.matcher(libOrExtJarLeafName).matches()) {
                            // Check for "*" in filename to prevent infinite recursion (shouldn't happen)
                            if (!libOrExtJarLeafName.contains("*")) {
                                acceptOrRejectLibOrExtJars(accept, libOrExtJarLeafName);
                            }
                            found = true;
                        }
                    }
                    if (!found && topLevelLog != null) {
                        topLevelLog.log("Could not find lib or ext jar matching wildcard: " + jarLeafName);
                    }
                } else {
                    // No wildcards, just accept or reject the named jar, if present
                    boolean found = false;
                    for (final String libOrExtJarPath : SystemJarFinder.getJreLibOrExtJars()) {
                        final String libOrExtJarLeafName = JarUtils.leafName(libOrExtJarPath);
                        if (jarLeafName.equals(libOrExtJarLeafName)) {
                            if (accept) {
                                scanSpec.libOrExtJarAcceptReject.addToAccept(jarLeafName);
                            } else {
                                scanSpec.libOrExtJarAcceptReject.addToReject(jarLeafName);
                            }
                            if (topLevelLog != null) {
                                topLevelLog.log((accept ? "Accepting" : "Rejecting") + " lib or ext jar: " + libOrExtJarPath);
                            }
                            found = true;
                            break;
                        }
                    }
                    if (!found && topLevelLog != null) {
                        topLevelLog.log("Could not find lib or ext jar: " + jarLeafName);
                    }
                }
            }
        }
    }

    public ClassGraph acceptLibOrExtJars(final String... jarLeafNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptLibOrExtJars(String...)} instead.
     *
     * @param jarLeafNames
     *            The leafnames of the lib/ext jar(s) that should be scanned (e.g. {@code "mylib.jar"}). May contain
     *            a wildcard glob ({@code '*'}). Note that if you call this method with no parameters, all JRE/JDK
     *            "lib/" or "ext/" jars will be accepted.
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptLibOrExtJars(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistLibOrExtJars(final String... jarLeafNames) {
        return acceptLibOrExtJars(jarLeafNames);
    }

    public ClassGraph rejectLibOrExtJars(final String... jarLeafNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectLibOrExtJars(String...)} instead.
     *
     * @param jarLeafNames
     *            The leafnames of the lib/ext jar(s) that should not be scanned (e.g.
     *            {@code "jre/lib/badlib.jar"}). May contain a wildcard glob ({@code '*'}). If you call this method
     *            with no parameters, all JRE/JDK {@code "lib/"} or {@code "ext/"} jars will be rejected.
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectLibOrExtJars(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistLibOrExtJars(final String... jarLeafNames) {
        return rejectLibOrExtJars(jarLeafNames);
    }

    public ClassGraph acceptModules(final String... moduleNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptModules(String...)} instead.
     *
     * @param moduleNames
     *            The names of the modules that should be scanned. May contain a wildcard glob ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptModules(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistModules(final String... moduleNames) {
        return acceptModules(moduleNames);
    }

    public ClassGraph rejectModules(final String... moduleNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectModules(String...)} instead.
     *
     * @param moduleNames
     *            The names of the modules that should not be scanned. May contain a wildcard glob ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectModules(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistModules(final String... moduleNames) {
        return rejectModules(moduleNames);
    }

    public ClassGraph acceptClasspathElementsContainingResourcePath(final String... resourcePaths) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #acceptClasspathElementsContainingResourcePath(String...)} instead.
     *
     * @param resourcePaths
     *            The resource paths, any of which must be present in a classpath element for the classpath element
     *            to be scanned. May contain a wildcard glob ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #acceptClasspathElementsContainingResourcePath(String...)} instead.
     */
    @Deprecated
    public ClassGraph whitelistClasspathElementsContainingResourcePath(final String... resourcePaths) {
        return acceptClasspathElementsContainingResourcePath(resourcePaths);
    }

    public ClassGraph rejectClasspathElementsContainingResourcePath(final String... resourcePaths) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Use {@link #rejectClasspathElementsContainingResourcePath(String...)} instead.
     *
     * @param resourcePaths
     *            The resource paths which cause a classpath not to be scanned if any are present in a classpath
     *            element for the classpath element. May contain a wildcard glob ({@code '*'}).
     * @return this (for method chaining).
     * @deprecated Use {@link #rejectClasspathElementsContainingResourcePath(String...)} instead.
     */
    @Deprecated
    public ClassGraph blacklistClasspathElementsContainingResourcePath(final String... resourcePaths) {
        return rejectClasspathElementsContainingResourcePath(resourcePaths);
    }

    public ClassGraph enableRemoteJarScanning() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableURLScheme(final String scheme) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableSystemJarsAndModules() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph setMaxBufferedJarRAMSize(final int maxBufferedJarRAMSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableMemoryMapping() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassGraph enableMultiReleaseVersions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassGraph enableRealtimeLogging() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * A callback used to process the result of a successful asynchronous scan.
     */
    @FunctionalInterface
    public interface ScanResultProcessor {

        /**
         * Process the result of an asynchronous scan after scanning has completed.
         *
         * @param scanResult
         *            the {@link ScanResult} to process.
         */
        void processScanResult(ScanResult scanResult);
    }

    /**
     * A callback used to handle failure during an asynchronous scan.
     */
    @FunctionalInterface
    public interface FailureHandler {

        /**
         * Called on scanning failure during an asynchronous scan.
         *
         * @param throwable
         *            the {@link Throwable} that was thrown during scanning.
         */
        void onFailure(Throwable throwable);
    }

    public void scanAsync(final ExecutorService executorService, final int numParallelTasks, final ScanResultProcessor scanResultProcessor, final FailureHandler failureHandler) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Asynchronously scans the classpath for matching files, returning a {@code Future<ScanResult>}. You should
     * assign the wrapped {@link ScanResult} in a try-with-resources statement, or manually close it when you are
     * finished with it.
     *
     * @param performScan
     *            If true, performing a scan. If false, only fetching the classpath.
     * @param executorService
     *            A custom {@link ExecutorService} to use for scheduling worker tasks.
     * @param numParallelTasks
     *            The number of parallel tasks to break the work into during the most CPU-intensive stage of
     *            classpath scanning. Ideally the ExecutorService will have at least this many threads available.
     * @return a {@code Future<ScanResult>}, that when resolved using get() yields a new {@link ScanResult} object
     *         representing the result of the scan.
     */
    private Future<ScanResult> scanAsync(final boolean performScan, final ExecutorService executorService, final int numParallelTasks) {
        try {
            return executorService.submit(new Scanner(performScan, scanSpec, executorService, numParallelTasks, /* scanResultProcessor = */
            null, /* failureHandler = */
            null, reflectionUtils, topLevelLog));
        } catch (final InterruptedException e) {
            // Interrupted during the Scanner constructor's execution (specifically, by getModuleOrder(),
            // which is unlikely to ever actually be interrupted -- but this exception needs to be caught).
            return executorService.submit(new Callable<ScanResult>() {

                @Override
                public ScanResult call() throws Exception {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            });
        }
    }

    public Future<ScanResult> scanAsync(final ExecutorService executorService, final int numParallelTasks) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScanResult scan(final ExecutorService executorService, final int numParallelTasks) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScanResult scan(final int numThreads) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScanResult scan() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    ScanResult getClasspathScanResult(final AutoCloseableExecutorService executorService) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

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
}
