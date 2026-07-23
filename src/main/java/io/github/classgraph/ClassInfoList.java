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
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import io.github.classgraph.ClassInfo.ReachableAndDirectlyRelatedClasses;
import nonapi.io.github.classgraph.scanspec.ScanSpec;
import nonapi.io.github.classgraph.utils.CollectionUtils;

/**
 * A <i>uniquified</i> (deduplicated) list of {@link ClassInfo} objects, which stores both reachable classes
 * (obtained through a given class relationship, either by direct relationship or through an indirect path), and
 * directly related classes (classes reachable through a direct relationship only). (By default, accessing a
 * {@link ClassInfoList} as a {@link List} returns only reachable classes; by calling {@link #directOnly()}, you can
 * get the directly related classes.)
 *
 * <p>
 * Most {@link ClassInfoList} objects returned by ClassGraph are sorted into lexicographical order by the value of
 * {@link ClassInfo#getName()}. One exception to this is the classes returned by
 * {@link ClassInfo#getSuperclasses()}, which are in ascending order of the class hierarchy.
 */
public class ClassInfoList extends MappableInfoList<ClassInfo> {

    /**
     * Directly related classes.
     */
    // N.B. this is marked transient to keep Scrutinizer happy, since thi class extends ArrayList, which is
    // Serializable, so all fields must be serializable (and Set is an interface, so is not Serializable).
    // Marking this transient will mean direct relationships will be lost on serialization, but the
    // Serializable interface is not widely used today anyway.
    private transient final Set<ClassInfo> directlyRelatedClasses;

    /**
     * Whether to sort by name.
     */
    private final boolean sortByName;

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = 1L;

    /**
     * An unmodifiable empty {@link ClassInfoList}.
     */
    static final ClassInfoList EMPTY_LIST = new ClassInfoList();

    static {
        EMPTY_LIST.makeUnmodifiable();
    }

    public static ClassInfoList emptyList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Construct a modifiable list of {@link ClassInfo} objects, consisting of reachable classes (obtained through
     * the transitive closure) and directly related classes (one step away in the graph).
     *
     * @param reachableClasses
     *            reachable classes
     * @param directlyRelatedClasses
     *            directly related classes
     * @param sortByName
     *            whether to sort by name
     */
    ClassInfoList(final Set<ClassInfo> reachableClasses, final Set<ClassInfo> directlyRelatedClasses, final boolean sortByName) {
        super(reachableClasses);
        this.sortByName = sortByName;
        if (sortByName) {
            // It's a bit dicey calling CollectionUtils.sortIfNotEmpty(this) from within a constructor,
            // but the super-constructor has been called, so it should be fine :-)
            CollectionUtils.sortIfNotEmpty(this);
        }
        // If directlyRelatedClasses was not provided, then assume all reachable classes were directly related
        this.directlyRelatedClasses = directlyRelatedClasses == null ? reachableClasses : directlyRelatedClasses;
    }

    /**
     * Construct a modifiable list of {@link ClassInfo} objects.
     *
     * @param reachableAndDirectlyRelatedClasses
     *            reachable and directly related classes
     * @param sortByName
     *            whether to sort by name
     */
    ClassInfoList(final ReachableAndDirectlyRelatedClasses reachableAndDirectlyRelatedClasses, final boolean sortByName) {
        this(reachableAndDirectlyRelatedClasses.reachableClasses, reachableAndDirectlyRelatedClasses.directlyRelatedClasses, sortByName);
    }

    /**
     * Construct a modifiable list of {@link ClassInfo} objects, where each class is directly related.
     *
     * @param reachableClasses
     *            reachable classes
     * @param sortByName
     *            whether to sort by name
     */
    ClassInfoList(final Set<ClassInfo> reachableClasses, final boolean sortByName) {
        this(reachableClasses, /* directlyRelatedClasses = */
        null, sortByName);
    }

    /**
     * Construct a new empty modifiable list of {@link ClassInfo} objects.
     */
    public ClassInfoList() {
        super(1);
        this.sortByName = false;
        directlyRelatedClasses = new HashSet<>(2);
    }

    /**
     * Construct a new empty modifiable list of {@link ClassInfo} objects, given a size hint.
     *
     * @param sizeHint
     *            the size hint.
     */
    public ClassInfoList(final int sizeHint) {
        super(sizeHint);
        this.sortByName = false;
        directlyRelatedClasses = new HashSet<>(2);
    }

    /**
     * Construct a new modifiable empty {@link ClassInfoList}, given an initial list of {@link ClassInfo} objects.
     *
     * <p>
     * If the passed {@link Collection} is not a {@link Set}, then the {@link ClassInfo} objects will be uniquified
     * (by adding them to a set) before they are added to the returned list. {@link ClassInfo} objects in the
     * returned list will be sorted by name.
     *
     * @param classInfoCollection
     *            the initial collection of {@link ClassInfo} objects to add to the {@link ClassInfoList}.
     */
    public ClassInfoList(final Collection<ClassInfo> classInfoCollection) {
        this(//
        classInfoCollection instanceof Set ? (Set<ClassInfo>) classInfoCollection : //
        new HashSet<>(classInfoCollection), /* directlyRelatedClasses = */
        null, /* sortByName = */
        true);
    }

    // -------------------------------------------------------------------------------------------------------------
    public <T> List<Class<T>> loadClasses(final Class<T> superclassOrInterfaceType, final boolean ignoreExceptions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public <T> List<Class<T>> loadClasses(final Class<T> superclassOrInterfaceType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Class<?>> loadClasses(final boolean ignoreExceptions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Class<?>> loadClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassInfoList directOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassInfoList union(final ClassInfoList... others) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList intersect(final ClassInfoList... others) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList exclude(final ClassInfoList other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Filter a {@link ClassInfoList} using a predicate mapping a {@link ClassInfo} object to a boolean, producing
     * another {@link ClassInfoList} for all items in the list for which the predicate is true.
     */
    @FunctionalInterface
    public interface ClassInfoFilter {

        /**
         * Whether or not to allow a {@link ClassInfo} list item through the filter.
         *
         * @param classInfo
         *            The {@link ClassInfo} item to filter.
         * @return Whether or not to allow the item through the filter. If true, the item is copied to the output
         *         list; if false, it is excluded.
         */
        boolean accept(ClassInfo classInfo);
    }

    public ClassInfoList filter(final ClassInfoFilter filter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassInfoList getStandardClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getInterfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getInterfacesAndAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getImplementedInterfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getEnums() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getRecords() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getAssignableTo(final ClassInfo superclassOrInterface) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public String generateGraphVizDotFileFromInterClassDependencies(final float sizeX, final float sizeY, final boolean includeExternalClasses) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateGraphVizDotFileFromInterClassDependencies(final float sizeX, final float sizeY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateGraphVizDotFileFromInterClassDependencies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Deprecated: use {@link #generateGraphVizDotFileFromInterClassDependencies()} instead.
     *
     * @deprecated Use {@link #generateGraphVizDotFileFromInterClassDependencies()} instead.
     * @return the GraphViz file contents.
     * @throws IllegalArgumentException
     *             if this {@link ClassInfoList} is empty or {@link ClassGraph#enableInterClassDependencies()} was
     *             not called before scanning (since there would be nothing to graph).
     */
    @Deprecated
    public String generateGraphVizDotFileFromClassDependencies() {
        return generateGraphVizDotFileFromInterClassDependencies();
    }

    // -------------------------------------------------------------------------------------------------------------
    public String generateGraphVizDotFile(final float sizeX, final float sizeY, final boolean showFields, final boolean showFieldTypeDependencyEdges, final boolean showMethods, final boolean showMethodTypeDependencyEdges, final boolean showAnnotations, final boolean useSimpleNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateGraphVizDotFile(final float sizeX, final float sizeY, final boolean showFields, final boolean showFieldTypeDependencyEdges, final boolean showMethods, final boolean showMethodTypeDependencyEdges, final boolean showAnnotations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateGraphVizDotFile(final float sizeX, final float sizeY) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateGraphVizDotFile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void generateGraphVizDotFile(final File file) throws IOException {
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
