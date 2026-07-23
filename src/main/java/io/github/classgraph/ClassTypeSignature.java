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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import io.github.classgraph.Classfile.TypePathNode;
import nonapi.io.github.classgraph.types.ParseException;
import nonapi.io.github.classgraph.types.Parser;
import nonapi.io.github.classgraph.types.TypeUtils;
import nonapi.io.github.classgraph.types.TypeUtils.ModifierType;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * A class type signature (called "ClassSignature" in the classfile documentation).
 */
public final class ClassTypeSignature extends HierarchicalTypeSignature {

    /**
     * The class info.
     */
    private final ClassInfo classInfo;

    /**
     * The class type parameters.
     */
    final List<TypeParameter> typeParameters;

    /**
     * The superclass type.
     */
    private final ClassRefTypeSignature superclassSignature;

    /**
     * The superinterface signatures.
     */
    private final List<ClassRefTypeSignature> superinterfaceSignatures;

    /**
     * The throws signatures (usually null). These are only present in Scala classes, if the class is marked up with
     * {@code @throws}, and they violate the classfile spec (#495), but we parse them anyway.
     */
    private final List<ClassRefOrTypeVariableSignature> throwsSignatures;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Constructor.
     *
     * @param classInfo
     *            the {@link ClassInfo} object of the class.
     * @param typeParameters
     *            The class type parameters.
     * @param superclassSignature
     *            The superclass signature.
     * @param superinterfaceSignatures
     *            The superinterface signature(s).
     * @param throwsSignatures
     *            the throws signatures (these are actually invalid, but can be added by Scala: #495). Usually null.
     */
    private ClassTypeSignature(final ClassInfo classInfo, final List<TypeParameter> typeParameters, final ClassRefTypeSignature superclassSignature, final List<ClassRefTypeSignature> superinterfaceSignatures, final List<ClassRefOrTypeVariableSignature> throwsSignatures) {
        super();
        this.classInfo = classInfo;
        this.typeParameters = typeParameters;
        this.superclassSignature = superclassSignature;
        this.superinterfaceSignatures = superinterfaceSignatures;
        this.throwsSignatures = throwsSignatures;
    }

    /**
     * Constructor used to create synthetic class type descriptor (#662).
     *
     * @param classInfo
     *            The class.
     * @param superclass
     *            The superclass.
     * @param interfaces
     *            The implemented interfaces.
     */
    ClassTypeSignature(final ClassInfo classInfo, final ClassInfo superclass, final ClassInfoList interfaces) {
        super();
        this.classInfo = classInfo;
        this.typeParameters = Collections.emptyList();
        ClassRefTypeSignature superclassSignature = null;
        try {
            superclassSignature = superclass == null ? null : (ClassRefTypeSignature) TypeSignature.parse("L" + superclass.getName().replace('.', '/') + ";", classInfo.getName());
        } catch (final ParseException e) {
            // Silently fail (should not happen)
        }
        this.superclassSignature = superclassSignature;
        this.superinterfaceSignatures = interfaces == null || interfaces.isEmpty() ? Collections.<ClassRefTypeSignature>emptyList() : new ArrayList<ClassRefTypeSignature>(interfaces.size());
        if (interfaces != null) {
            for (final ClassInfo iface : interfaces) {
                try {
                    final ClassRefTypeSignature ifaceSignature = (ClassRefTypeSignature) TypeSignature.parse("L" + iface.getName().replace('.', '/') + ";", classInfo.getName());
                    this.superinterfaceSignatures.add(ifaceSignature);
                } catch (final ParseException e) {
                    // Silently fail (should not happen)
                }
            }
        }
        this.throwsSignatures = null;
    }

    // -------------------------------------------------------------------------------------------------------------
    public List<TypeParameter> getTypeParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassRefTypeSignature getSuperclassSignature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ClassRefTypeSignature> getSuperinterfaceSignatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    List<ClassRefOrTypeVariableSignature> getThrowsSignatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void addTypeAnnotation(final List<TypePathNode> typePath, final AnnotationInfo annotationInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /* (non-Javadoc)
     * @see io.github.classgraph.ScanResultObject#getClassName()
     */
    @Override
    protected String getClassName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see io.github.classgraph.ScanResultObject#getClassInfo()
     */
    @Override
    protected ClassInfo getClassInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /* (non-Javadoc)
     * @see io.github.classgraph.ScanResultObject#setScanResult(io.github.classgraph.ScanResult)
     */
    @Override
    void setScanResult(final ScanResult scanResult) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void findReferencedClassNames(final Set<String> refdClassNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void findReferencedClassInfo(final Map<String, ClassInfo> classNameToClassInfo, final Set<ClassInfo> refdClassInfo, final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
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

    // -------------------------------------------------------------------------------------------------------------
    void toStringInternal(final String className, final boolean useSimpleNames, final int modifiers, final boolean isAnnotation, final boolean isInterface, final AnnotationInfoList annotationsToExclude, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void toStringInternal(final boolean useSimpleNames, final AnnotationInfoList annotationsToExclude, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static ClassTypeSignature parse(final String typeDescriptor, final ClassInfo classInfo) throws ParseException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
