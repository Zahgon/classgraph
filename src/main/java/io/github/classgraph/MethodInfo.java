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
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import io.github.classgraph.ClassInfo.RelType;
import io.github.classgraph.Classfile.MethodTypeAnnotationDecorator;
import nonapi.io.github.classgraph.types.ParseException;
import nonapi.io.github.classgraph.types.TypeUtils;
import nonapi.io.github.classgraph.types.TypeUtils.ModifierType;
import nonapi.io.github.classgraph.utils.Assert;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * Holds metadata about methods of a class encountered during a scan. All values are taken directly out of the
 * classfile for the class.
 */
public class MethodInfo extends ClassMemberInfo implements Comparable<MethodInfo> {

    /**
     * The parsed type descriptor.
     */
    private transient MethodTypeSignature typeDescriptor;

    /**
     * The parsed type signature (or null if none). Method parameter types are unaligned.
     */
    private transient MethodTypeSignature typeSignature;

    /**
     * Unaligned parameter names. These are only produced in JDK8+, and only if the commandline switch `-parameters`
     * is provided at compiletime.
     */
    private String[] parameterNames;

    /**
     * Unaligned parameter modifiers. These are only produced in JDK8+, and only if the commandline switch
     * `-parameters` is provided at compiletime.
     */
    private int[] parameterModifiers;

    /**
     * Unaligned parameter annotations.
     */
    AnnotationInfo[][] parameterAnnotationInfo;

    /**
     * Aligned method parameter info.
     */
    private transient MethodParameterInfo[] parameterInfo;

    /**
     * True if this method has a body.
     */
    private boolean hasBody;

    /**
     * The minimum line number for the body of this method, or 0 if unknown.
     */
    private int minLineNum;

    /**
     * The maximum line number for the body of this method, or 0 if unknown.
     */
    private int maxLineNum;

    /**
     * The type annotation decorators for the {@link MethodTypeSignature} instance.
     */
    private transient List<MethodTypeAnnotationDecorator> typeAnnotationDecorators;

    private String[] thrownExceptionNames;

    private transient ClassInfoList thrownExceptions;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Default constructor for deserialization.
     */
    MethodInfo() {
        super();
    }

    /**
     * Constructor.
     *
     * @param definingClassName
     *            The name of the enclosing class.
     * @param methodName
     *            The name of the method.
     * @param methodAnnotationInfo
     *            The list of {@link AnnotationInfo} objects for any annotations on the method.
     * @param modifiers
     *            The method modifier bits.
     * @param typeDescriptorStr
     *            The internal method type descriptor string.
     * @param typeSignatureStr
     *            The internal method type signature string, or null if none.
     * @param parameterNames
     *            The parameter names.
     * @param parameterModifiers
     *            The parameter modifiers.
     * @param parameterAnnotationInfo
     *            The parameter {@link AnnotationInfo}.
     * @param hasBody
     *            True if this method has a body.
     * @param minLineNum
     *            The minimum line number for the body of this method, or 0 if unknown.
     * @param maxLineNum
     *            The maximum line number for the body of this method, or 0 if unknown.
     * @param methodTypeAnnotationDecorators
     *            Decorator lambdas for method type annotations.
     * @param thrownExceptionNames
     *            exceptions thrown by this method.
     */
    MethodInfo(final String definingClassName, final String methodName, final AnnotationInfoList methodAnnotationInfo, final int modifiers, final String typeDescriptorStr, final String typeSignatureStr, final String[] parameterNames, final int[] parameterModifiers, final AnnotationInfo[][] parameterAnnotationInfo, final boolean hasBody, final int minLineNum, final int maxLineNum, final List<MethodTypeAnnotationDecorator> methodTypeAnnotationDecorators, final String[] thrownExceptionNames) {
        super(definingClassName, methodName, modifiers, typeDescriptorStr, typeSignatureStr, methodAnnotationInfo);
        this.parameterNames = parameterNames;
        this.parameterModifiers = parameterModifiers;
        this.parameterAnnotationInfo = parameterAnnotationInfo;
        this.hasBody = hasBody;
        this.minLineNum = minLineNum;
        this.maxLineNum = maxLineNum;
        this.typeAnnotationDecorators = methodTypeAnnotationDecorators;
        this.thrownExceptionNames = thrownExceptionNames;
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getModifiersStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodTypeSignature getTypeDescriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodTypeSignature getTypeSignature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public MethodTypeSignature getTypeSignatureOrTypeDescriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getThrownExceptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getThrownExceptionNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public boolean isConstructor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSynchronized() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isBridge() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isVarArgs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isNative() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAbstract() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStrict() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasBody() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMinLineNum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxLineNum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDefault() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public MethodParameterInfo[] getParameterInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public boolean hasParameterAnnotation(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasParameterAnnotation(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Load and return the classes of each of the method parameters.
     *
     * @return An array of the {@link Class} references for each method parameter.
     */
    private Class<?>[] loadParameterClasses() {
        final MethodParameterInfo[] allParameterInfo = getParameterInfo();
        final List<Class<?>> parameterClasses = new ArrayList<>(allParameterInfo.length);
        for (final MethodParameterInfo mpi : allParameterInfo) {
            final TypeSignature parameterType = mpi.getTypeSignatureOrTypeDescriptor();
            TypeSignature actualParameterType;
            if (parameterType instanceof TypeVariableSignature) {
                final TypeVariableSignature tvs = (TypeVariableSignature) parameterType;
                final TypeParameter t = tvs.resolve();
                if (t.classBound != null) {
                    // Use class bound of type variable as concrete type, if available,
                    // in preference to using first interface bound (ignores interface
                    // bound(s), if present)
                    actualParameterType = t.classBound;
                } else if (t.interfaceBounds != null && !t.interfaceBounds.isEmpty()) {
                    // Use first interface bound of type variable as concrete type
                    // (ignores 2nd and subsequent interface bound(s), if present)
                    actualParameterType = t.interfaceBounds.get(0);
                } else {
                    // Sanity check, should not happen
                    throw new IllegalArgumentException("TypeVariableSignature has no bounds");
                }
            } else {
                actualParameterType = parameterType;
            }
            parameterClasses.add(actualParameterType.loadClass());
        }
        return parameterClasses.toArray(new Class<?>[0]);
    }

    public Method loadClassAndGetMethod() throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Constructor<?> loadClassAndGetConstructor() throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void handleRepeatableAnnotations(final Set<String> allRepeatableAnnotationNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /* (non-Javadoc)
     * @see io.github.classgraph.ScanResultObject#setScanResult(io.github.classgraph.ScanResult)
     */
    @Override
    void setScanResult(final ScanResult scanResult) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void findReferencedClassInfo(final Map<String, ClassInfo> classNameToClassInfo, final Set<ClassInfo> refdClassInfo, final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public boolean equals(final Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int compareTo(final MethodInfo other) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    protected void toString(final boolean useSimpleNames, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
