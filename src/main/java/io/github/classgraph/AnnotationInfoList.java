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
import java.lang.annotation.Repeatable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import io.github.classgraph.ClassInfo.RelType;
import nonapi.io.github.classgraph.utils.Assert;
import nonapi.io.github.classgraph.utils.CollectionUtils;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * A list of {@link AnnotationInfo} objects.
 */
public class AnnotationInfoList extends MappableInfoList<AnnotationInfo> {

    /**
     * The set of annotations directly related to a class or method and not inherited through a meta-annotated
     * annotation. This field is nullable, as the annotation info list is incrementally built. See
     * {@link #directOnly()}.
     */
    private AnnotationInfoList directlyRelatedAnnotations;

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = 1L;

    /**
     * An unmodifiable empty {@link AnnotationInfoList}.
     */
    static final AnnotationInfoList EMPTY_LIST = new AnnotationInfoList();

    static {
        EMPTY_LIST.makeUnmodifiable();
    }

    public static AnnotationInfoList emptyList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Construct a new modifiable empty list of {@link AnnotationInfo} objects.
     */
    public AnnotationInfoList() {
        super();
    }

    /**
     * Construct a new modifiable empty list of {@link AnnotationInfo} objects, given a size hint.
     *
     * @param sizeHint
     *            the size hint
     */
    public AnnotationInfoList(final int sizeHint) {
        super(sizeHint);
    }

    /**
     * Construct a new modifiable empty {@link AnnotationInfoList}, given an initial list of {@link AnnotationInfo}
     * objects.
     *
     * @param reachableAnnotations
     *            the reachable annotations
     */
    public AnnotationInfoList(final AnnotationInfoList reachableAnnotations) {
        // If only reachable annotations are given, treat all of them as direct
        this(reachableAnnotations, reachableAnnotations);
    }

    /**
     * Constructor.
     *
     * @param reachableAnnotations
     *            the reachable annotations
     * @param directlyRelatedAnnotations
     *            the directly related annotations
     */
    AnnotationInfoList(final AnnotationInfoList reachableAnnotations, final AnnotationInfoList directlyRelatedAnnotations) {
        super(reachableAnnotations);
        this.directlyRelatedAnnotations = directlyRelatedAnnotations;
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Filter an {@link AnnotationInfoList} using a predicate mapping an {@link AnnotationInfo} object to a boolean,
     * producing another {@link AnnotationInfoList} for all items in the list for which the predicate is true.
     */
    @FunctionalInterface
    public interface AnnotationInfoFilter {

        /**
         * Whether or not to allow an {@link AnnotationInfo} list item through the filter.
         *
         * @param annotationInfo
         *            The {@link AnnotationInfo} item to filter.
         * @return Whether or not to allow the item through the filter. If true, the item is copied to the output
         *         list; if false, it is excluded.
         */
        boolean accept(AnnotationInfo annotationInfo);
    }

    public AnnotationInfoList filter(final AnnotationInfoFilter filter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    protected void findReferencedClassInfo(final Map<String, ClassInfo> classNameToClassInfo, final Set<ClassInfo> refdClassInfo, final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void handleRepeatableAnnotations(final Set<String> allRepeatableAnnotationNames, final ClassInfo containingClassInfo, final RelType forwardRelType, final RelType reverseRelType0, final RelType reverseRelType1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Find the transitive closure of meta-annotations.
     *
     * @param ai
     *            the annotationInfo object
     * @param allAnnotationsOut
     *            annotations out
     * @param visited
     *            visited
     */
    private static void findMetaAnnotations(final AnnotationInfo ai, final AnnotationInfoList allAnnotationsOut, final Set<ClassInfo> visited) {
        final ClassInfo annotationClassInfo = ai.getClassInfo();
        if (annotationClassInfo != null && annotationClassInfo.annotationInfo != null && // Don't get in a cycle
        visited.add(annotationClassInfo)) {
            for (final AnnotationInfo metaAnnotationInfo : annotationClassInfo.annotationInfo) {
                final ClassInfo metaAnnotationClassInfo = metaAnnotationInfo.getClassInfo();
                final String metaAnnotationClassName = metaAnnotationClassInfo.getName();
                // Don't treat java.lang.annotation annotations as meta-annotations
                if (!metaAnnotationClassName.startsWith("java.lang.annotation.")) {
                    // Add the meta-annotation to the transitive closure
                    allAnnotationsOut.add(metaAnnotationInfo);
                    // Recurse to meta-meta-annotation
                    findMetaAnnotations(metaAnnotationInfo, allAnnotationsOut, visited);
                }
            }
        }
    }

    static AnnotationInfoList getIndirectAnnotations(final AnnotationInfoList directAnnotationInfo, final ClassInfo annotatedClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public AnnotationInfoList directOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public AnnotationInfoList getRepeatable(final Class<? extends Annotation> annotationClass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfoList getRepeatable(final String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /* (non-Javadoc)
     * @see java.util.ArrayList#equals(java.lang.Object)
     */
    @Override
    public boolean equals(final Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see java.util.ArrayList#hashCode()
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
