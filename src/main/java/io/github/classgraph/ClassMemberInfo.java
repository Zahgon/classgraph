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
import nonapi.io.github.classgraph.utils.Assert;

/**
 * Holds metadata about class members of a class encountered during a scan. All values are taken directly out of the
 * classfile for the class.
 */
public abstract class ClassMemberInfo extends ScanResultObject implements HasName {

    /**
     * Defining class name.
     */
    protected String declaringClassName;

    /**
     * The name of the class member.
     */
    protected String name;

    /**
     * Class member modifiers.
     */
    protected int modifiers;

    /**
     * The JVM-internal type descriptor (missing type parameters, but including types for synthetic and mandated
     * class member parameters).
     */
    protected String typeDescriptorStr;

    /**
     * The type signature (may have type parameter information included, if present and available). Class member
     * parameter types are unaligned.
     */
    protected String typeSignatureStr;

    /**
     * The annotation on the class member, if any.
     */
    protected AnnotationInfoList annotationInfo;

    /**
     * The annotation infos, once they are loaded
     */
    private AnnotationInfoList annotationInfoRef;

    /**
     * Default constructor for deserialization.
     */
    ClassMemberInfo() {
        super();
    }

    /**
     * Constructor.
     *
     * @param definingClassName
     *            The class the member is defined within.
     * @param memberName
     *            The name of the class member.
     * @param modifiers
     *            The class member modifiers.
     * @param typeDescriptorStr
     *            The class member type descriptor.
     * @param typeSignatureStr
     *            The class member type signature.
     * @param annotationInfo
     *            {@link AnnotationInfo} for any annotations on the class member.
     */
    public ClassMemberInfo(final String definingClassName, final String memberName, final int modifiers, final String typeDescriptorStr, final String typeSignatureStr, final AnnotationInfoList annotationInfo) {
        super();
        this.declaringClassName = definingClassName;
        this.name = memberName;
        this.modifiers = modifiers;
        this.typeDescriptorStr = typeDescriptorStr;
        this.typeSignatureStr = typeSignatureStr;
        this.annotationInfo = annotationInfo == null || annotationInfo.isEmpty() ? null : annotationInfo;
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public ClassInfo getClassInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getClassName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public int getModifiers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the modifiers as a string, e.g. "public static final". For the modifier bits, call getModifiers().
     *
     * @return The modifiers modifiers, as a string.
     */
    public abstract String getModifiersStr();

    public boolean isPublic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPrivate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProtected() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStatic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFinal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSynthetic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Returns the parsed type descriptor for the class member, which will not include type parameters. If you need
     * generic type parameters, call {@link #getTypeSignature()} instead.
     *
     * @return The parsed type descriptor string for the class member.
     */
    public abstract HierarchicalTypeSignature getTypeDescriptor();

    public String getTypeDescriptorStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the parsed type signature for the class member, possibly including type parameters. If this returns
     * null, that no type signature information is available for this class member, call
     * {@link #getTypeDescriptor()} instead.
     *
     * @return The parsed type signature for the class member, or null if not available.
     * @throws IllegalArgumentException
     *             if the class member type signature cannot be parsed (this should only be thrown in the case of
     *             classfile corruption, or a compiler bug that causes an invalid type signature to be written to
     *             the classfile).
     */
    public abstract HierarchicalTypeSignature getTypeSignature();

    public String getTypeSignatureStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the type signature for the class member, possibly including type parameters. If the type signature is
     * null, indicating that no type signature information is available for this class member, returns the type
     * descriptor instead.
     *
     * @return The parsed type signature for the class member, or if not available, the parsed type descriptor for
     *         the class member.
     */
    public abstract HierarchicalTypeSignature getTypeSignatureOrTypeDescriptor();

    public String getTypeSignatureOrTypeDescriptorStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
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
}
