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
package nonapi.io.github.classgraph.json;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Collection;
import java.util.Map;

/**
 * Information on the type of a field.
 */
class FieldTypeInfo {

    /**
     * The field.
     */
    final Field field;

    /**
     * The type of the field after any concrete type arguments of a specific subclass have been substituted into
     * type parameter variables. There may still be type variables present, if the subclass itself has unresolved
     * type variables.
     */
    private final Type fieldTypePartiallyResolved;

    /**
     * True if the field still has unresolved type variables from the defining subclass.
     */
    private final boolean hasUnresolvedTypeVariables;

    /**
     * If the type of this field is a type variable, it could be any type, so we need to defer getting and caching
     * the constructor in this case.
     */
    private final boolean isTypeVariable;

    /**
     * The index of the type: 0 for non-primitive type; 1-8 for primitive types.
     */
    private final PrimitiveType primitiveType;

    /**
     * The constructor with int-valued size hint for the type of the field, or null if this is not a Collection or
     * Map.
     */
    private Constructor<?> constructorForFieldTypeWithSizeHint;

    /**
     * The default (no-arg) constructor for the type of the field, or null if this is a primitive field, or if
     * intConstructorForFieldType is non-null.
     */
    private Constructor<?> defaultConstructorForFieldType;

    /**
     * The Enum PrimitiveType.
     */
    private enum PrimitiveType {

        /**
         * Non-primitive type.
         */
        NON_PRIMITIVE,
        /**
         * Integer type.
         */
        INTEGER,
        /**
         * Long type.
         */
        LONG,
        /**
         * Short type.
         */
        SHORT,
        /**
         * Double type.
         */
        DOUBLE,
        /**
         * Float type.
         */
        FLOAT,
        /**
         * Boolean type.
         */
        BOOLEAN,
        /**
         * Byte type.
         */
        BYTE,
        /**
         * Character type.
         */
        CHARACTER,
        /**
         * Class reference
         */
        CLASS_REF
    }

    /**
     * Check if the type has type variables.
     *
     * @param type
     *            the type
     * @return true if the type has type variables.
     */
    private static boolean hasTypeVariables(final Type type) {
        if (type instanceof TypeVariable<?> || type instanceof GenericArrayType) {
            return true;
        } else if (type instanceof ParameterizedType) {
            for (final Type arg : ((ParameterizedType) type).getActualTypeArguments()) {
                if (hasTypeVariables(arg)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Constructor.
     *
     * @param field
     *            the field
     * @param fieldTypePartiallyResolved
     *            the field type, partially resolved
     * @param classFieldCache
     *            the class field cache
     */
    public FieldTypeInfo(final Field field, final Type fieldTypePartiallyResolved, final ClassFieldCache classFieldCache) {
        this.field = field;
        this.fieldTypePartiallyResolved = fieldTypePartiallyResolved;
        this.isTypeVariable = fieldTypePartiallyResolved instanceof TypeVariable<?>;
        this.hasUnresolvedTypeVariables = isTypeVariable || hasTypeVariables(fieldTypePartiallyResolved);
        final boolean isArray = fieldTypePartiallyResolved instanceof GenericArrayType || (fieldTypePartiallyResolved instanceof Class<?> && ((Class<?>) fieldTypePartiallyResolved).isArray());
        if (isArray || isTypeVariable) {
            this.primitiveType = PrimitiveType.NON_PRIMITIVE;
        } else {
            // Get type index of field, for speed in calling setFieldValue
            final Class<?> fieldRawType = JSONUtils.getRawType(fieldTypePartiallyResolved);
            if (fieldRawType == Integer.TYPE) {
                this.primitiveType = PrimitiveType.INTEGER;
            } else if (fieldRawType == Long.TYPE) {
                this.primitiveType = PrimitiveType.LONG;
            } else if (fieldRawType == Short.TYPE) {
                this.primitiveType = PrimitiveType.SHORT;
            } else if (fieldRawType == Double.TYPE) {
                this.primitiveType = PrimitiveType.DOUBLE;
            } else if (fieldRawType == Float.TYPE) {
                this.primitiveType = PrimitiveType.FLOAT;
            } else if (fieldRawType == Boolean.TYPE) {
                this.primitiveType = PrimitiveType.BOOLEAN;
            } else if (fieldRawType == Byte.TYPE) {
                this.primitiveType = PrimitiveType.BYTE;
            } else if (fieldRawType == Character.TYPE) {
                this.primitiveType = PrimitiveType.CHARACTER;
            } else if (fieldRawType == Class.class) {
                this.primitiveType = PrimitiveType.CLASS_REF;
            } else {
                this.primitiveType = PrimitiveType.NON_PRIMITIVE;
            }
            // Get default constructor for field type, if field is not of basic type, and not an array, and not
            // a type variable
            if (!JSONUtils.isBasicValueType(fieldRawType)) {
                if (Collection.class.isAssignableFrom(fieldRawType) || Map.class.isAssignableFrom(fieldRawType)) {
                    constructorForFieldTypeWithSizeHint = classFieldCache.getConstructorWithSizeHintForConcreteTypeOf(fieldRawType);
                }
                if (constructorForFieldTypeWithSizeHint == null) {
                    defaultConstructorForFieldType = classFieldCache.getDefaultConstructorForConcreteTypeOf(fieldRawType);
                }
            }
        }
    }

    public Constructor<?> getConstructorForFieldTypeWithSizeHint(final Type fieldTypeFullyResolved, final ClassFieldCache classFieldCache) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Constructor<?> getDefaultConstructorForFieldType(final Type fieldTypeFullyResolved, final ClassFieldCache classFieldCache) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Type getFullyResolvedFieldType(final TypeResolutions typeResolutions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void setFieldValue(final Object containingObj, final Object value) {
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
