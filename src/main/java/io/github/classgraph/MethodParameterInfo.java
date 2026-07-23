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
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import nonapi.io.github.classgraph.utils.Assert;

/**
 * Information on the parameters of a method.
 *
 * @author lukehutch
 */
public class MethodParameterInfo {

    /**
     * The containing method.
     */
    private final MethodInfo methodInfo;

    /**
     * The annotation info.
     */
    final AnnotationInfo[] annotationInfo;

    /**
     * The modifiers.
     */
    private final int modifiers;

    /**
     * The type descriptor.
     */
    private final TypeSignature typeDescriptor;

    /**
     * The type signature.
     */
    private final TypeSignature typeSignature;

    /**
     * The parameter name.
     */
    private final String name;

    /**
     * The scan result.
     */
    private ScanResult scanResult;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Constructor.
     *
     * @param methodInfo
     *            The {@link MethodInfo} for the defining method.
     * @param annotationInfo
     *            {@link AnnotationInfo} for any annotations on this method parameter.
     * @param modifiers
     *            The method parameter modifiers.
     * @param typeDescriptor
     *            The method parameter type descriptor.
     * @param typeSignature
     *            The method parameter type signature.
     * @param name
     *            The method parameter name.
     */
    MethodParameterInfo(final MethodInfo methodInfo, final AnnotationInfo[] annotationInfo, final int modifiers, final TypeSignature typeDescriptor, final TypeSignature typeSignature, final String name) {
        this.methodInfo = methodInfo;
        this.name = name;
        this.modifiers = modifiers;
        this.typeDescriptor = typeDescriptor;
        this.typeSignature = typeSignature;
        this.annotationInfo = annotationInfo;
    }

    // -------------------------------------------------------------------------------------------------------------
    public MethodInfo getMethodInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getModifiers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getModifiersStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TypeSignature getTypeSignature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TypeSignature getTypeDescriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TypeSignature getTypeSignatureOrTypeDescriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfoList getAnnotationInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfo getAnnotationInfo(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfo getAnnotationInfo(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfoList getAnnotationInfoRepeatable(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AnnotationInfoList getAnnotationInfoRepeatable(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAnnotation(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAnnotation(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    protected void setScanResult(final ScanResult scanResult) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFinal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSynthetic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isMandated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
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

    static void modifiersToString(final int modifiers, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    protected void toString(final boolean useSimpleNames, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toStringWithSimpleNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
