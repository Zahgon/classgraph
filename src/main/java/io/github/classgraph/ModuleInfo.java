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

import java.lang.annotation.Annotation;
import java.net.URI;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import nonapi.io.github.classgraph.utils.Assert;
import nonapi.io.github.classgraph.utils.CollectionUtils;

/**
 * Holds metadata about a package encountered during a scan.
 */
public class ModuleInfo implements Comparable<ModuleInfo>, HasName {

    /**
     * The name of the module.
     */
    private String name;

    /**
     * The classpath element.
     */
    private transient ClasspathElement classpathElement;

    /**
     * The {@link ModuleRef}.
     */
    private transient ModuleRef moduleRef;

    /**
     * The location of the module as a URI.
     */
    private transient URI locationURI;

    /**
     * Unique {@link AnnotationInfo} objects for any annotations on the module-info.class file, if present, else
     * null.
     */
    private Set<AnnotationInfo> annotationInfoSet;

    /**
     * {@link AnnotationInfo} objects for any annotations on the module-info.class file, if present, else null.
     */
    private AnnotationInfoList annotationInfo;

    /**
     * {@link PackageInfo} objects for packages found within the class, if any, else null.
     */
    private Set<PackageInfo> packageInfoSet;

    /**
     * Set of classes in the module.
     */
    private Set<ClassInfo> classInfoSet;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Deerialization constructor.
     */
    ModuleInfo() {
        // Empty
    }

    /**
     * Construct a ModuleInfo object.
     *
     * @param moduleRef
     *            the module ref
     * @param classpathElement
     *            the classpath element
     */
    ModuleInfo(final ModuleRef moduleRef, final ClasspathElement classpathElement) {
        this.moduleRef = moduleRef;
        this.classpathElement = classpathElement;
        this.name = classpathElement.getModuleName();
    }

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public URI getLocation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ModuleRef getModuleRef() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void addClassInfo(final ClassInfo classInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfo getClassInfo(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void addPackageInfo(final PackageInfo packageInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PackageInfo getPackageInfo(final String packageName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PackageInfoList getPackageInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void setScanResult(final ScanResult scanResult) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addAnnotations(final AnnotationInfoList moduleAnnotations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfo getAnnotationInfo(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfo getAnnotationInfo(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfoList getAnnotationInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAnnotation(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAnnotation(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /* (non-Javadoc)
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     */
    @Override
    public int compareTo(final ModuleInfo other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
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
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
