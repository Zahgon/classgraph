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
import java.util.Set;
import io.github.classgraph.Classfile.TypePathNode;
import nonapi.io.github.classgraph.types.ParseException;
import nonapi.io.github.classgraph.types.Parser;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * A method type signature (called "MethodSignature" in the classfile documentation).
 */
public final class MethodTypeSignature extends HierarchicalTypeSignature {

    /**
     * The method type parameters.
     */
    final List<TypeParameter> typeParameters;

    /**
     * The method parameter type signatures.
     */
    private final List<TypeSignature> parameterTypeSignatures;

    /**
     * The method result type.
     */
    private final TypeSignature resultType;

    /**
     * The throws type signatures.
     */
    private final List<ClassRefOrTypeVariableSignature> throwsSignatures;

    /**
     * Any type annotation(s) on an explicit receiver parameter.
     */
    private AnnotationInfoList receiverTypeAnnotationInfo;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Constructor.
     *
     * @param typeParameters
     *            The type parameters for the method.
     * @param paramTypes
     *            The parameter types for the method.
     * @param resultType
     *            The return type for the method.
     * @param throwsSignatures
     *            The throws signatures for the method.
     */
    private MethodTypeSignature(final List<TypeParameter> typeParameters, final List<TypeSignature> paramTypes, final TypeSignature resultType, final List<ClassRefOrTypeVariableSignature> throwsSignatures) {
        super();
        this.typeParameters = typeParameters;
        this.parameterTypeSignatures = paramTypes;
        this.resultType = resultType;
        this.throwsSignatures = throwsSignatures;
    }

    // -------------------------------------------------------------------------------------------------------------
    public List<TypeParameter> getTypeParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    List<TypeSignature> getParameterTypeSignatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TypeSignature getResultType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ClassRefOrTypeVariableSignature> getThrowsSignatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void addTypeAnnotation(final List<TypePathNode> typePath, final AnnotationInfo annotationInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addRecieverTypeAnnotation(final AnnotationInfo annotationInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfoList getReceiverTypeAnnotationInfo() {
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
    @Override
    protected void toStringInternal(final boolean useSimpleNames, final AnnotationInfoList annotationsToExclude, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static MethodTypeSignature parse(final String typeDescriptor, final String definingClassName) throws ParseException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
