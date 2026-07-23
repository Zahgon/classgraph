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
import java.lang.annotation.Annotation;
import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import io.github.classgraph.Classfile.ClassContainment;
import io.github.classgraph.Classfile.ClassTypeAnnotationDecorator;
import io.github.classgraph.FieldInfoList.FieldInfoFilter;
import nonapi.io.github.classgraph.json.Id;
import nonapi.io.github.classgraph.reflection.ReflectionUtils;
import nonapi.io.github.classgraph.scanspec.ScanSpec;
import nonapi.io.github.classgraph.types.ParseException;
import nonapi.io.github.classgraph.types.Parser;
import nonapi.io.github.classgraph.types.TypeUtils;
import nonapi.io.github.classgraph.types.TypeUtils.ModifierType;
import nonapi.io.github.classgraph.utils.Assert;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * Holds metadata about a class encountered during a scan.
 */
public class ClassInfo extends ScanResultObject implements Comparable<ClassInfo>, HasName {

    /**
     * The name of the class.
     */
    @Id
    protected String name;

    /**
     * Class modifier flags, e.g. Modifier.PUBLIC
     */
    private int modifiers;

    /**
     * True if the class is a record.
     */
    private boolean isRecord;

    /**
     * This annotation has the {@link Inherited} meta-annotation, which means that any class that this annotation is
     * applied to also implicitly causes the annotation to annotate all subclasses too.
     */
    boolean isInherited;

    /**
     * The minor version of the classfile format for this class' classfile.
     */
    private int classfileMinorVersion;

    /**
     * The major version of the classfile format for this class' classfile.
     */
    private int classfileMajorVersion;

    /**
     * The class type signature string.
     */
    protected String typeSignatureStr;

    /**
     * The class type signature, parsed.
     */
    private transient ClassTypeSignature typeSignature;

    /**
     * The synthetic class type descriptor.
     */
    private transient ClassTypeSignature typeDescriptor;

    /**
     * The name of the source file this class has been compiled from
     */
    private String sourceFile;

    /**
     * The fully-qualified defining method name, for anonymous inner classes.
     */
    private String fullyQualifiedDefiningMethodName;

    /**
     * If true, this class is only being referenced by another class' classfile as a superclass / implemented
     * interface / annotation, but this class is not itself an accepted (non-rejected) class, or in a accepted
     * (non-rejected) package.
     *
     * If false, this classfile was matched during scanning (i.e. its classfile contents read), i.e. this class is a
     * accepted (and non-rejected) class in an accepted (and non-rejected) package.
     */
    protected boolean isExternalClass = true;

    /**
     * Set to true when the class is actually scanned (as opposed to just referenced as a superclass, interface or
     * annotation of a scanned class).
     */
    protected boolean isScannedClass;

    /**
     * The classpath element that this class was found within.
     */
    transient ClasspathElement classpathElement;

    /**
     * The {@link Resource} for the classfile of this class.
     */
    protected transient Resource classfileResource;

    /**
     * The classloader this class was obtained from.
     */
    transient ClassLoader classLoader;

    /**
     * Info on the class module.
     */
    ModuleInfo moduleInfo;

    /**
     * Info on the package containing the class.
     */
    PackageInfo packageInfo;

    /**
     * Info on class annotations, including optional annotation param values.
     */
    AnnotationInfoList annotationInfo;

    /**
     * Info on fields.
     */
    FieldInfoList fieldInfo;

    /**
     * Info on fields.
     */
    MethodInfoList methodInfo;

    /**
     * For annotations, the default values of parameters.
     */
    AnnotationParameterValueList annotationDefaultParamValues;

    /**
     * The type annotation decorators for the {@link ClassTypeSignature} instance.
     */
    transient List<ClassTypeAnnotationDecorator> typeAnnotationDecorators;

    /**
     * Names of classes referenced by this class in class refs and type signatures in the constant pool of the
     * classfile.
     */
    private Set<String> referencedClassNames;

    /**
     * A list of ClassInfo objects for classes referenced by this class. Derived from {@link #referencedClassNames}
     * when the relevant {@link ClassInfo} objects are created.
     */
    private ClassInfoList referencedClasses;

    /**
     * Set to true once any Object[] arrays of boxed types in annotationDefaultParamValues have been lazily
     * converted to primitive arrays.
     */
    transient boolean annotationDefaultParamValuesHasBeenConvertedToPrimitive;

    /**
     * The set of classes related to this one.
     */
    private Map<RelType, Set<ClassInfo>> relatedClasses;

    /**
     * The override order for a class' fields or methods (base class, followed by interfaces, followed by
     * superclasses).
     */
    private transient List<ClassInfo> overrideOrder;

    /**
     * The override order for a class' methods (base class, followed by superclasses, followed by interfaces).
     */
    private transient List<ClassInfo> methodOverrideOrder;

    /**
     * The annotations, once they are loaded
     */
    private ClassInfoList annotationsRef;

    /**
     * The annotation infos, once they are loaded
     */
    private AnnotationInfoList annotationInfoRef;

    // -------------------------------------------------------------------------------------------------------------
    /**
     * The modifier bit for annotations.
     */
    private static final int ANNOTATION_CLASS_MODIFIER = 0x2000;

    /**
     * The constant empty return value used when no classes are reachable.
     */
    private static final //
    ReachableAndDirectlyRelatedClasses //
    NO_REACHABLE_CLASSES = new ReachableAndDirectlyRelatedClasses(Collections.<ClassInfo>emptySet(), Collections.<ClassInfo>emptySet());

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Default constructor for deserialization.
     */
    ClassInfo() {
        super();
    }

    /**
     * Constructor.
     *
     * @param name
     *            the name
     * @param classModifiers
     *            the class modifiers
     * @param classfileResource
     *            the classfile resource
     */
    @SuppressWarnings("null")
    protected ClassInfo(final String name, final int classModifiers, final Resource classfileResource) {
        super();
        this.name = name;
        if (name.endsWith(";")) {
            // Spot check to make sure class names were parsed from descriptors
            throw new IllegalArgumentException("Bad class name");
        }
        setModifiers(classModifiers);
        this.classfileResource = classfileResource;
        this.relatedClasses = new EnumMap<>(RelType.class);
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * How classes are related.
     */
    enum RelType {

        // Classes:
        /**
         * Superclasses of this class, if this is a regular class.
         *
         * <p>
         * (Should consist of only one entry, or null if superclass is java.lang.Object or unknown).
         */
        SUPERCLASSES,
        /**
         * Subclasses of this class, if this is a regular class.
         */
        SUBCLASSES,
        /**
         * Indicates that an inner class is contained within this one.
         */
        CONTAINS_INNER_CLASS,
        /**
         * Indicates that an outer class contains this one. (Should only have zero or one entries.)
         */
        CONTAINED_WITHIN_OUTER_CLASS,
        // Interfaces:
        /**
         * Interfaces that this class implements, if this is a regular class, or superinterfaces, if this is an
         * interface.
         *
         * <p>
         * (May also include annotations, since annotations are interfaces, so you can implement an annotation.)
         */
        IMPLEMENTED_INTERFACES,
        /**
         * Classes that implement this interface (including sub-interfaces), if this is an interface.
         */
        CLASSES_IMPLEMENTING,
        // Class annotations:
        /**
         * Annotations on this class, if this is a regular class, or meta-annotations on this annotation, if this is
         * an annotation.
         */
        CLASS_ANNOTATIONS,
        /**
         * Classes annotated with this annotation, if this is an annotation.
         */
        CLASSES_WITH_ANNOTATION,
        // Method annotations:
        /**
         * Annotations on one or more methods of this class.
         */
        METHOD_ANNOTATIONS,
        /**
         * Classes that have one or more methods annotated with this annotation, if this is an annotation.
         */
        CLASSES_WITH_METHOD_ANNOTATION,
        /**
         * Classes that have one or more non-private (inherited) methods annotated with this annotation, if this is
         * an annotation.
         */
        CLASSES_WITH_NONPRIVATE_METHOD_ANNOTATION,
        /**
         * Annotations on one or more parameters of methods of this class.
         */
        METHOD_PARAMETER_ANNOTATIONS,
        /**
         * Classes that have one or more methods that have one or more parameters annotated with this annotation, if
         * this is an annotation.
         */
        CLASSES_WITH_METHOD_PARAMETER_ANNOTATION,
        /**
         * Classes that have one or more non-private (inherited) methods that have one or more parameters annotated
         * with this annotation, if this is an annotation.
         */
        CLASSES_WITH_NONPRIVATE_METHOD_PARAMETER_ANNOTATION,
        // Field annotations:
        /**
         * Annotations on one or more fields of this class.
         */
        FIELD_ANNOTATIONS,
        /**
         * Classes that have one or more fields annotated with this annotation, if this is an annotation.
         */
        CLASSES_WITH_FIELD_ANNOTATION,
        /**
         * Classes that have one or more non-private (inherited) fields annotated with this annotation, if this is
         * an annotation.
         */
        CLASSES_WITH_NONPRIVATE_FIELD_ANNOTATION
    }

    boolean addRelatedClass(final RelType relType, final ClassInfo classInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static ClassInfo getOrCreateClassInfo(final String className, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setClassfileVersion(final int minorVersion, final int majorVersion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setModifiers(final int modifiers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setIsInterface(final boolean isInterface) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setIsAnnotation(final boolean isAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setIsRecord(final boolean isRecord) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setSourceFile(final String sourceFile) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addTypeDecorators(final List<ClassTypeAnnotationDecorator> classTypeAnnotationDecorators) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void addSuperclass(final String superclassName, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addImplementedInterface(final String interfaceName, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static void addClassContainment(final List<ClassContainment> classContainmentEntries, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addFullyQualifiedDefiningMethodName(final String fullyQualifiedDefiningMethodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addClassAnnotation(final AnnotationInfo classAnnotationInfo, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Add field or method annotation cross-links.
     *
     * @param annotationInfoList
     *            the annotation info list
     * @param isField
     *            the is field
     * @param modifiers
     *            the field or method modifiers
     * @param classNameToClassInfo
     *            the map from class name to class info
     */
    private void addFieldOrMethodAnnotationInfo(final AnnotationInfoList annotationInfoList, final boolean isField, final int modifiers, final Map<String, ClassInfo> classNameToClassInfo) {
        if (annotationInfoList != null) {
            for (final AnnotationInfo fieldAnnotationInfo : annotationInfoList) {
                final ClassInfo annotationClassInfo = getOrCreateClassInfo(fieldAnnotationInfo.getName(), classNameToClassInfo);
                annotationClassInfo.setModifiers(ANNOTATION_CLASS_MODIFIER);
                // Mark this class as having a field or method with this annotation
                this.addRelatedClass(isField ? RelType.FIELD_ANNOTATIONS : RelType.METHOD_ANNOTATIONS, annotationClassInfo);
                annotationClassInfo.addRelatedClass(isField ? RelType.CLASSES_WITH_FIELD_ANNOTATION : RelType.CLASSES_WITH_METHOD_ANNOTATION, this);
                // For non-private methods/fields, also add to nonprivate (inherited) mapping
                if (!Modifier.isPrivate(modifiers)) {
                    annotationClassInfo.addRelatedClass(isField ? RelType.CLASSES_WITH_NONPRIVATE_FIELD_ANNOTATION : RelType.CLASSES_WITH_NONPRIVATE_METHOD_ANNOTATION, this);
                }
            }
        }
    }

    void addFieldInfo(final FieldInfoList fieldInfoList, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addMethodInfo(final MethodInfoList methodInfoList, final Map<String, ClassInfo> classNameToClassInfo) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setTypeSignature(final String typeSignatureStr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void addAnnotationParamDefaultValues(final AnnotationParameterValueList paramNamesAndValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static ClassInfo addScannedClass(final String className, final int classModifiers, final boolean isExternalClass, final Map<String, ClassInfo> classNameToClassInfo, final ClasspathElement classpathElement, final Resource classfileResource) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * The class type to return.
     */
    private enum ClassType {

        /**
         * Get all class types.
         */
        ALL,
        /**
         * A standard class (not an interface or annotation).
         */
        STANDARD_CLASS,
        /**
         * An interface (this is named "implemented interface" rather than just "interface" to distinguish it from
         * an annotation.)
         */
        IMPLEMENTED_INTERFACE,
        /**
         * An annotation.
         */
        ANNOTATION,
        /**
         * An interface or annotation (used since you can actually implement an annotation).
         */
        INTERFACE_OR_ANNOTATION,
        /**
         * An enum.
         */
        ENUM,
        /**
         * A record type.
         */
        RECORD
    }

    /**
     * Filter classes according to scan spec and class type.
     *
     * @param classes
     *            the classes
     * @param scanSpec
     *            the scan spec
     * @param strictAccept
     *            If true, exclude class if it is external, if external classes are not enabled
     * @param classTypes
     *            the class types
     * @return the filtered classes.
     */
    private static Set<ClassInfo> filterClassInfo(final Collection<ClassInfo> classes, final ScanSpec scanSpec, final boolean strictAccept, final ClassType... classTypes) {
        if (classes == null) {
            return Collections.emptySet();
        }
        boolean includeAllTypes = classTypes.length == 0;
        boolean includeStandardClasses = false;
        boolean includeImplementedInterfaces = false;
        boolean includeAnnotations = false;
        boolean includeEnums = false;
        boolean includeRecords = false;
        for (final ClassType classType : classTypes) {
            switch(classType) {
                case ALL:
                    includeAllTypes = true;
                    break;
                case STANDARD_CLASS:
                    includeStandardClasses = true;
                    break;
                case IMPLEMENTED_INTERFACE:
                    includeImplementedInterfaces = true;
                    break;
                case ANNOTATION:
                    includeAnnotations = true;
                    break;
                case INTERFACE_OR_ANNOTATION:
                    includeImplementedInterfaces = includeAnnotations = true;
                    break;
                case ENUM:
                    includeEnums = true;
                    break;
                case RECORD:
                    includeRecords = true;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown ClassType: " + classType);
            }
        }
        if (includeStandardClasses && includeImplementedInterfaces && includeAnnotations) {
            includeAllTypes = true;
        }
        final Set<ClassInfo> classInfoSetFiltered = new LinkedHashSet<>(classes.size());
        for (final ClassInfo classInfo : classes) {
            // Check class type against requested type(s)
            final boolean includeType = //
            includeAllTypes || //
            includeStandardClasses && classInfo.isStandardClass() || //
            includeImplementedInterfaces && classInfo.isImplementedInterface() || //
            includeAnnotations && classInfo.isAnnotation() || //
            includeEnums && classInfo.isEnum() || includeRecords && classInfo.isRecord();
            // Return external (non-accepted) classes if viewing class hierarchy "upwards"
            final boolean acceptClass = !classInfo.isExternalClass || scanSpec.enableExternalClasses || !strictAccept;
            // If class is of correct type, and class is accepted, and class/package are not explicitly rejected
            if (includeType && acceptClass && !scanSpec.classOrPackageIsRejected(classInfo.name)) {
                // Class passed accept criteria
                classInfoSetFiltered.add(classInfo);
            }
        }
        return classInfoSetFiltered;
    }

    /**
     * A set of classes that indirectly reachable through a directed path, for a given relationship type, and a set
     * of classes that is directly related (only one relationship step away).
     */
    static class ReachableAndDirectlyRelatedClasses {

        /**
         * The reachable classes.
         */
        final Set<ClassInfo> reachableClasses;

        /**
         * The directly related classes.
         */
        final Set<ClassInfo> directlyRelatedClasses;

        /**
         * Constructor.
         *
         * @param reachableClasses
         *            the reachable classes
         * @param directlyRelatedClasses
         *            the directly related classes
         */
        private ReachableAndDirectlyRelatedClasses(final Set<ClassInfo> reachableClasses, final Set<ClassInfo> directlyRelatedClasses) {
            this.reachableClasses = reachableClasses;
            this.directlyRelatedClasses = directlyRelatedClasses;
        }
    }

    /**
     * Get the classes related to this one (the transitive closure) for the given relationship type, and those
     * directly related.
     *
     * @param relType
     *            the relationship type
     * @param strictAccept
     *            If true, exclude class if it is external, if external classes are not enabled
     * @param classTypes
     *            the class types to accept
     * @return the reachable and directly related classes
     */
    private ReachableAndDirectlyRelatedClasses filterClassInfo(final RelType relType, final boolean strictAccept, final ClassType... classTypes) {
        Set<ClassInfo> directlyRelatedClasses = this.relatedClasses.get(relType);
        if (directlyRelatedClasses == null) {
            return NO_REACHABLE_CLASSES;
        } else {
            // Clone collection to prevent users modifying contents accidentally or intentionally
            directlyRelatedClasses = new LinkedHashSet<>(directlyRelatedClasses);
        }
        final Set<ClassInfo> reachableClasses = new LinkedHashSet<>(directlyRelatedClasses);
        if (relType == RelType.METHOD_ANNOTATIONS || relType == RelType.METHOD_PARAMETER_ANNOTATIONS || relType == RelType.FIELD_ANNOTATIONS) {
            // For method and field annotations, need to change the RelType when finding meta-annotations
            for (final ClassInfo annotation : directlyRelatedClasses) {
                reachableClasses.addAll(annotation.filterClassInfo(RelType.CLASS_ANNOTATIONS, strictAccept).reachableClasses);
            }
        } else if (relType == RelType.CLASSES_WITH_METHOD_ANNOTATION || relType == RelType.CLASSES_WITH_NONPRIVATE_METHOD_ANNOTATION || relType == RelType.CLASSES_WITH_METHOD_PARAMETER_ANNOTATION || relType == RelType.CLASSES_WITH_NONPRIVATE_METHOD_PARAMETER_ANNOTATION || relType == RelType.CLASSES_WITH_FIELD_ANNOTATION || relType == RelType.CLASSES_WITH_NONPRIVATE_FIELD_ANNOTATION) {
            // If looking for meta-annotated methods or fields, need to find all meta-annotated annotations, then
            // look for the methods or fields that they annotate
            for (final ClassInfo subAnnotation : this.filterClassInfo(RelType.CLASSES_WITH_ANNOTATION, strictAccept, ClassType.ANNOTATION).reachableClasses) {
                final Set<ClassInfo> annotatedClasses = subAnnotation.relatedClasses.get(relType);
                if (annotatedClasses != null) {
                    reachableClasses.addAll(annotatedClasses);
                }
            }
        } else {
            // For other relationship types, the reachable type stays the same over the transitive closure. Find the
            // transitive closure, breaking cycles where necessary.
            final LinkedList<ClassInfo> queue = new LinkedList<>(directlyRelatedClasses);
            while (!queue.isEmpty()) {
                final ClassInfo head = queue.removeFirst();
                final Set<ClassInfo> headRelatedClasses = head.relatedClasses.get(relType);
                if (headRelatedClasses != null) {
                    for (final ClassInfo directlyReachableFromHead : headRelatedClasses) {
                        // Don't get in cycle
                        if (reachableClasses.add(directlyReachableFromHead)) {
                            queue.add(directlyReachableFromHead);
                        }
                    }
                }
            }
        }
        if (reachableClasses.isEmpty()) {
            return NO_REACHABLE_CLASSES;
        }
        if (relType == RelType.CLASS_ANNOTATIONS || relType == RelType.METHOD_ANNOTATIONS || relType == RelType.METHOD_PARAMETER_ANNOTATIONS || relType == RelType.FIELD_ANNOTATIONS) {
            // Special case -- don't inherit java.lang.annotation.* meta-annotations as related meta-annotations
            // (but still return them as direct meta-annotations on annotation classes).
            Set<ClassInfo> reachableClassesToRemove = null;
            for (final ClassInfo reachableClassInfo : reachableClasses) {
                // Remove all java.lang.annotation annotations that are not directly related to this class
                if (reachableClassInfo.getName().startsWith("java.lang.annotation.") && !directlyRelatedClasses.contains(reachableClassInfo)) {
                    if (reachableClassesToRemove == null) {
                        reachableClassesToRemove = new LinkedHashSet<>();
                    }
                    reachableClassesToRemove.add(reachableClassInfo);
                }
            }
            if (reachableClassesToRemove != null) {
                reachableClasses.removeAll(reachableClassesToRemove);
            }
        }
        return new ReachableAndDirectlyRelatedClasses(filterClassInfo(reachableClasses, scanResult.scanSpec, strictAccept, classTypes), filterClassInfo(directlyRelatedClasses, scanResult.scanSpec, strictAccept, classTypes));
    }

    // -------------------------------------------------------------------------------------------------------------
    static ClassInfoList getAllClasses(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ClassInfoList getAllEnums(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ClassInfoList getAllRecords(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ClassInfoList getAllStandardClasses(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ClassInfoList getAllImplementedInterfaceClasses(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ClassInfoList getAllAnnotationClasses(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static ClassInfoList getAllInterfacesOrAnnotationClasses(final Collection<ClassInfo> classes, final ScanSpec scanSpec) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Predicates
    @Override
    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static String getSimpleName(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSimpleName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ModuleInfo getModuleInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PackageInfo getPackageInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPackageName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isExternalClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getClassfileMinorVersion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getClassfileMajorVersion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getModifiers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getModifiersStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPublic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPrivate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isProtected() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isPackageVisible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAbstract() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSynthetic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFinal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStatic() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInterface() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInterfaceOrAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnum() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isRecord() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isStandardClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isArrayClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean extendsSuperclass(final Class<?> superclass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean extendsSuperclass(final String superclassName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isInnerClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOuterClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAnonymousInnerClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isImplementedInterface() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean implementsInterface(final Class<?> interfaceClazz) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean implementsInterface(final String interfaceName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAnnotation(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasAnnotation(final String annotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredField(final String fieldName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasField(final String fieldName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredFieldAnnotation(final Class<? extends Annotation> annotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredFieldAnnotation(final String fieldAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasFieldAnnotation(final Class<? extends Annotation> fieldAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasFieldAnnotation(final String fieldAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredMethod(final String methodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMethod(final String methodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredMethodAnnotation(final Class<? extends Annotation> methodAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredMethodAnnotation(final String methodAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMethodAnnotation(final Class<? extends Annotation> methodAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMethodAnnotation(final String methodAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredMethodParameterAnnotation(final Class<? extends Annotation> methodParameterAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasDeclaredMethodParameterAnnotation(final String methodParameterAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMethodParameterAnnotation(final Class<? extends Annotation> methodParameterAnnotation) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMethodParameterAnnotation(final String methodParameterAnnotationName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Recurse to interfaces and superclasses to get the order that fields are overridden in.
     *
     * @param visited
     *            visited
     * @param overrideOrderOut
     *            the override order
     * @return the override order
     */
    private List<ClassInfo> getFieldOverrideOrder(final Set<ClassInfo> visited, final List<ClassInfo> overrideOrderOut) {
        if (visited.add(this)) {
            overrideOrderOut.add(this);
            for (final ClassInfo iface : getInterfaces()) {
                iface.getFieldOverrideOrder(visited, overrideOrderOut);
            }
            final ClassInfo superclass = getSuperclass();
            if (superclass != null) {
                superclass.getFieldOverrideOrder(visited, overrideOrderOut);
            }
        }
        return overrideOrderOut;
    }

    /**
     * Get the order that fields are overridden in (base class first).
     *
     * @return the override order
     */
    private List<ClassInfo> getFieldOverrideOrder() {
        if (overrideOrder == null) {
            overrideOrder = getFieldOverrideOrder(new HashSet<ClassInfo>(), new ArrayList<ClassInfo>());
        }
        return overrideOrder;
    }

    /**
     * Recurse to collect classes and interfaces in the order of overridden methods, in descending priority.
     * <p>
     * First collects all direct super classes, as their methods always have a higher priority than any method
     * declared by an interface. Iterates over interfaces and inserts those extending already found interfaces
     * before them in the output. The order of unrelated interfaces is unspecified.
     * <p>
     * See Java Language Specification 8.4.8 for details.
     *
     * @param visited
     *            non-null set of already visited ClassInfos
     * @param overrideOrderOut
     *            non-null outgoing list of ClassInfos in descending override order.
     * @return the overrideOrderOut instance
     */
    private List<ClassInfo> getMethodOverrideOrder(final Set<ClassInfo> visited, final List<ClassInfo> overrideOrderOut) {
        if (!visited.add(this)) {
            return overrideOrderOut;
        }
        //collect concrete super classes first, simply add to overrideOrder
        if (!isInterfaceOrAnnotation()) {
            overrideOrderOut.add(this);
            //iterate over direct super classes first, they have the highest priority regarding method overrides
            final ClassInfo superclass = getSuperclass();
            if (superclass != null) {
                superclass.getMethodOverrideOrder(visited, overrideOrderOut);
            }
            for (final ClassInfo iface : getInterfaces()) {
                iface.getMethodOverrideOrder(visited, overrideOrderOut);
            }
            return overrideOrderOut;
        }
        // overrideOrderOut already contains all concrete classes now.
        // This is an interface. If one of the extended interfaces is already in the output, then this needs to be
        // added before it.
        // Otherwise, this is unrelated to all collected ClassInfo so far and can simply be added to the result.
        // The compiler should've prevented inheriting unrelated interfaces with methods having the same signature.
        // Can still happen thanks to dynamically linking a different interface during runtime, for which the
        // returned order is undefined.
        final ClassInfoList interfaces = getInterfaces();
        int minIndex = Integer.MAX_VALUE;
        for (final ClassInfo iface : interfaces) {
            if (!visited.contains(iface)) {
                continue;
            }
            final int currIdx = overrideOrderOut.indexOf(iface);
            minIndex = currIdx >= 0 && currIdx < minIndex ? currIdx : minIndex;
        }
        if (minIndex == Integer.MAX_VALUE) {
            overrideOrderOut.add(this);
        } else {
            overrideOrderOut.add(minIndex, this);
        }
        // Add interfaces to end of override order
        for (final ClassInfo iface : interfaces) {
            iface.getMethodOverrideOrder(visited, overrideOrderOut);
        }
        return overrideOrderOut;
    }

    /**
     * Get the order that methods are overridden in.
     *
     * @return the override order
     */
    private List<ClassInfo> getMethodOverrideOrder() {
        if (methodOverrideOrder == null) {
            methodOverrideOrder = getMethodOverrideOrder(new HashSet<ClassInfo>(), new ArrayList<ClassInfo>());
        }
        return methodOverrideOrder;
    }

    // -------------------------------------------------------------------------------------------------------------
    // Standard classes
    public ClassInfoList getSubclasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getSuperclasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfo getSuperclass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getOuterClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getInnerClasses() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFullyQualifiedDefiningMethodName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Interfaces
    public ClassInfoList getInterfaces() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesImplementing() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Annotations
    public ClassInfoList getAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the annotations or meta-annotations on fields, methods or method parametres declared by the class, (not
     * including fields, methods or method parameters declared by the interfaces or superclasses of this class).
     *
     * @param relType
     *            One of {@link RelType#FIELD_ANNOTATIONS}, {@link RelType#METHOD_ANNOTATIONS} or
     *            {@link RelType#METHOD_PARAMETER_ANNOTATIONS}.
     * @return A list of annotations or meta-annotations on fields or methods declared by the class, (not including
     *         fields or methods declared by the interfaces or superclasses of this class), as a list of
     *         {@link ClassInfo} objects, or the empty list if none.
     */
    private ClassInfoList getFieldOrMethodAnnotations(final RelType relType) {
        final boolean isField = relType == RelType.FIELD_ANNOTATIONS;
        if (!(isField ? scanResult.scanSpec.enableFieldInfo : scanResult.scanSpec.enableMethodInfo) || !scanResult.scanSpec.enableAnnotationInfo) {
            throw new IllegalArgumentException("Please call ClassGraph#enable" + (isField ? "Field" : "Method") + "Info() and " + "#enableAnnotationInfo() before #scan()");
        }
        final ReachableAndDirectlyRelatedClasses fieldOrMethodAnnotations = this.filterClassInfo(relType, /* strictAccept = */
        false, ClassType.ANNOTATION);
        final Set<ClassInfo> fieldOrMethodAnnotationsAndMetaAnnotations = new LinkedHashSet<>(fieldOrMethodAnnotations.reachableClasses);
        return new ClassInfoList(fieldOrMethodAnnotationsAndMetaAnnotations, fieldOrMethodAnnotations.directlyRelatedClasses, /* sortByName = */
        true);
    }

    /**
     * Get the classes that have this class as a field, method or method parameter annotation.
     *
     * @param relType
     *            One of {@link RelType#CLASSES_WITH_FIELD_ANNOTATION},
     *            {@link RelType#CLASSES_WITH_NONPRIVATE_FIELD_ANNOTATION},
     *            {@link RelType#CLASSES_WITH_METHOD_ANNOTATION},
     *            {@link RelType#CLASSES_WITH_NONPRIVATE_METHOD_ANNOTATION},
     *            {@link RelType#CLASSES_WITH_METHOD_PARAMETER_ANNOTATION}, or
     *            {@link RelType#CLASSES_WITH_NONPRIVATE_METHOD_PARAMETER_ANNOTATION}.
     * @return A list of classes that have a declared method with this annotation or meta-annotation, or the empty
     *         list if none.
     */
    private ClassInfoList getClassesWithFieldOrMethodAnnotation(final RelType relType) {
        final boolean isField = relType == RelType.CLASSES_WITH_FIELD_ANNOTATION || relType == RelType.CLASSES_WITH_NONPRIVATE_FIELD_ANNOTATION;
        if (!(isField ? scanResult.scanSpec.enableFieldInfo : scanResult.scanSpec.enableMethodInfo) || !scanResult.scanSpec.enableAnnotationInfo) {
            throw new IllegalArgumentException("Please call ClassGraph#enable" + (isField ? "Field" : "Method") + "Info() and " + "#enableAnnotationInfo() before #scan()");
        }
        final ReachableAndDirectlyRelatedClasses classesWithDirectlyAnnotatedFieldsOrMethods = this.filterClassInfo(relType, /* strictAccept = */
        !isExternalClass);
        final ReachableAndDirectlyRelatedClasses annotationsWithThisMetaAnnotation = this.filterClassInfo(RelType.CLASSES_WITH_ANNOTATION, /* strictAccept = */
        !isExternalClass, ClassType.ANNOTATION);
        if (annotationsWithThisMetaAnnotation.reachableClasses.isEmpty()) {
            // This annotation does not meta-annotate another annotation that annotates a method
            return new ClassInfoList(classesWithDirectlyAnnotatedFieldsOrMethods, /* sortByName = */
            true);
        } else {
            // Take the union of all classes with fields or methods directly annotated by this annotation,
            // and classes with fields or methods meta-annotated by this annotation
            final Set<ClassInfo> allClassesWithAnnotatedOrMetaAnnotatedFieldsOrMethods = new LinkedHashSet<>(classesWithDirectlyAnnotatedFieldsOrMethods.reachableClasses);
            for (final ClassInfo metaAnnotatedAnnotation : annotationsWithThisMetaAnnotation.reachableClasses) {
                allClassesWithAnnotatedOrMetaAnnotatedFieldsOrMethods.addAll(metaAnnotatedAnnotation.filterClassInfo(relType, /* strictAccept = */
                !metaAnnotatedAnnotation.isExternalClass).reachableClasses);
            }
            return new ClassInfoList(allClassesWithAnnotatedOrMetaAnnotatedFieldsOrMethods, classesWithDirectlyAnnotatedFieldsOrMethods.directlyRelatedClasses, /* sortByName = */
            true);
        }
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

    public AnnotationParameterValueList getAnnotationDefaultParameterValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    ClassInfoList getClassesWithAnnotationDirectOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Methods
    /**
     * Get the declared methods, constructors, and/or static initializer methods of the class.
     *
     * @param methodName
     *            the method name
     * @param getNormalMethods
     *            whether to get normal methods
     * @param getConstructorMethods
     *            whether to get constructor methods
     * @param getStaticInitializerMethods
     *            whether to get static initializer methods
     * @return the declared method info
     */
    private MethodInfoList getDeclaredMethodInfo(final String methodName, final boolean getNormalMethods, final boolean getConstructorMethods, final boolean getStaticInitializerMethods) {
        if (!scanResult.scanSpec.enableMethodInfo) {
            throw new IllegalArgumentException("Please call ClassGraph#enableMethodInfo() before #scan()");
        }
        if (methodInfo == null) {
            return MethodInfoList.EMPTY_LIST;
        }
        if (methodName == null) {
            // If no method name is provided, filter for methods with the right type (normal method / constructor /
            // static initializer)
            final MethodInfoList methodInfoList = new MethodInfoList();
            for (final MethodInfo mi : methodInfo) {
                final String miName = mi.getName();
                final boolean isConstructor = "<init>".equals(miName);
                // (Currently static initializer methods are never returned by public methods)
                final boolean isStaticInitializer = "<clinit>".equals(miName);
                if ((isConstructor && getConstructorMethods) || (isStaticInitializer && getStaticInitializerMethods) || (!isConstructor && !isStaticInitializer && getNormalMethods)) {
                    methodInfoList.add(mi);
                }
            }
            return methodInfoList;
        } else {
            // If method name is provided, filter for methods whose name matches, and ignore method type
            boolean hasMethodWithName = false;
            for (final MethodInfo f : methodInfo) {
                if (f.getName().equals(methodName)) {
                    hasMethodWithName = true;
                    break;
                }
            }
            if (!hasMethodWithName) {
                return MethodInfoList.EMPTY_LIST;
            }
            final MethodInfoList methodInfoList = new MethodInfoList();
            for (final MethodInfo mi : methodInfo) {
                if (mi.getName().equals(methodName)) {
                    methodInfoList.add(mi);
                }
            }
            return methodInfoList;
        }
    }

    /**
     * Get the methods, constructors, and/or static initializer methods of the class.
     *
     * @param methodName
     *            the method name
     * @param getNormalMethods
     *            whether to get normal methods
     * @param getConstructorMethods
     *            whether to get constructor methods
     * @param getStaticInitializerMethods
     *            whether to get static initializer methods
     * @return the method info
     */
    private MethodInfoList getMethodInfo(final String methodName, final boolean getNormalMethods, final boolean getConstructorMethods, final boolean getStaticInitializerMethods) {
        if (!scanResult.scanSpec.enableMethodInfo) {
            throw new IllegalArgumentException("Please call ClassGraph#enableMethodInfo() before #scan()");
        }
        // Implement method/constructor overriding
        final MethodInfoList methodInfoList = new MethodInfoList();
        final Set<Entry<String, String>> nameAndTypeDescriptorSet = new HashSet<>();
        for (final ClassInfo ci : getMethodOverrideOrder()) {
            for (final MethodInfo mi : ci.getDeclaredMethodInfo(methodName, getNormalMethods, getConstructorMethods, getStaticInitializerMethods)) {
                // If method/constructor has not been overridden by method of same name and type descriptor
                if (nameAndTypeDescriptorSet.add(new SimpleEntry<>(mi.getName(), mi.getTypeDescriptorStr()))) {
                    // Add method/constructor to output order
                    methodInfoList.add(mi);
                }
            }
        }
        return methodInfoList;
    }

    public MethodInfoList getDeclaredMethodInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getMethodInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getDeclaredConstructorInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getConstructorInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getDeclaredMethodAndConstructorInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getMethodAndConstructorInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getDeclaredMethodInfo(final String methodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MethodInfoList getMethodInfo(final String methodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getMethodAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getMethodParameterAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithMethodAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithMethodParameterAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    ClassInfoList getClassesWithMethodAnnotationDirectOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    ClassInfoList getClassesWithMethodParameterAnnotationDirectOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    // Fields
    public FieldInfoList getDeclaredFieldInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FieldInfoList getFieldInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FieldInfoList getEnumConstants() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Object> getEnumConstantObjects() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FieldInfo getDeclaredFieldInfo(final String fieldName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FieldInfo getFieldInfo(final String fieldName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getFieldAnnotations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassesWithFieldAnnotation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    ClassInfoList getClassesWithFieldAnnotationDirectOnly() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public ClassTypeSignature getTypeSignature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTypeSignatureStr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassTypeSignature getTypeSignatureOrTypeDescriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassTypeSignature getTypeDescriptor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSourceFile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    public URI getClasspathElementURI() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public URL getClasspathElementURL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public File getClasspathElementFile() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ModuleRef getModuleRef() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Resource getResource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public <T> Class<T> loadClass(final Class<T> superclassOrInterfaceType, final boolean ignoreExceptions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public <T> Class<T> loadClass(final Class<T> superclassOrInterfaceType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Class<?> loadClass(final boolean ignoreExceptions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Class<?> loadClass() {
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

    // -------------------------------------------------------------------------------------------------------------
    void handleRepeatableAnnotations(final Set<String> allRepeatableAnnotationNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void addReferencedClassNames(final Set<String> refdClassNames) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void findReferencedClassInfo(final Map<String, ClassInfo> classNameToClassInfo, final Set<ClassInfo> refdClassInfo, final LogNode log) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    void setReferencedClasses(final ClassInfoList refdClasses) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ClassInfoList getClassDependencies() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    public int compareTo(final ClassInfo o) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(final Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    @Override
    protected void toString(final boolean useSimpleNames, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
