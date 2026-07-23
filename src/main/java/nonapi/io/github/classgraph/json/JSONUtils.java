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

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.concurrent.Callable;
import nonapi.io.github.classgraph.reflection.ReflectionUtils;

/**
 * Utils for Java serialization and deserialization.
 */
public final class JSONUtils {

    private static Method isAccessibleMethod;

    private static Method setAccessibleMethod;

    private static Method trySetAccessibleMethod;

    static {
        // Find deprecated methods isAccessible/setAccessible, to remove compile-time warnings
        // TODO Switch to using  MethodHandles once this is fixed:
        // https://github.com/mojohaus/animal-sniffer/issues/67
        try {
            isAccessibleMethod = AccessibleObject.class.getDeclaredMethod("isAccessible");
        } catch (final Throwable t) {
            // Ignore
        }
        try {
            setAccessibleMethod = AccessibleObject.class.getDeclaredMethod("setAccessible", boolean.class);
        } catch (final Throwable t) {
            // Ignore
        }
        try {
            trySetAccessibleMethod = AccessibleObject.class.getDeclaredMethod("trySetAccessible");
        } catch (final Throwable t) {
            // Ignore
        }
    }

    private static boolean isAccessible(final AccessibleObject obj) {
        if (isAccessibleMethod != null) {
            // JDK 7/8: use isAccessible (deprecated in JDK 9+)
            try {
                if ((Boolean) isAccessibleMethod.invoke(obj)) {
                    return true;
                }
            } catch (final Throwable e) {
                // Ignore
            }
        }
        return false;
    }

    private static boolean tryMakeAccessible(final AccessibleObject obj) {
        if (setAccessibleMethod != null) {
            try {
                setAccessibleMethod.invoke(obj, true);
                return true;
            } catch (final Throwable e) {
                // Ignore
            }
        }
        if (trySetAccessibleMethod != null) {
            try {
                if ((Boolean) trySetAccessibleMethod.invoke(obj)) {
                    return true;
                }
            } catch (final Throwable e) {
                // Ignore
            }
        }
        return false;
    }

    public static boolean makeAccessible(final AccessibleObject obj, final ReflectionUtils reflectionUtils) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * JSON object key name for objects that are linked to from more than one object. Key name is only used if the
     * class that a JSON object was serialized from does not have its own id field annotated with {@link Id}.
     */
    static final String ID_KEY = "__ID";

    /**
     * JSON object reference id prefix.
     */
    static final String ID_PREFIX = "[#";

    /**
     * JSON object reference id suffix.
     */
    static final String ID_SUFFIX = "]";

    /**
     * JSON character-to-string escaping replacements -- see http://www.json.org/ under "string".
     */
    private static final String[] JSON_CHAR_REPLACEMENTS = new String[256];

    static {
        for (int c = 0; c < 256; c++) {
            if (c == 32) {
                c = 127;
            }
            final int nibble1 = c >> 4;
            final char hexDigit1 = nibble1 <= 9 ? (char) ('0' + nibble1) : (char) ('A' + nibble1 - 10);
            final int nibble0 = c & 0xf;
            final char hexDigit0 = nibble0 <= 9 ? (char) ('0' + nibble0) : (char) ('A' + nibble0 - 10);
            JSON_CHAR_REPLACEMENTS[c] = "\\u00" + hexDigit1 + "" + hexDigit0;
        }
        JSON_CHAR_REPLACEMENTS['"'] = "\\\"";
        JSON_CHAR_REPLACEMENTS['\\'] = "\\\\";
        JSON_CHAR_REPLACEMENTS['\n'] = "\\n";
        JSON_CHAR_REPLACEMENTS['\r'] = "\\r";
        JSON_CHAR_REPLACEMENTS['\t'] = "\\t";
        JSON_CHAR_REPLACEMENTS['\b'] = "\\b";
        JSON_CHAR_REPLACEMENTS['\f'] = "\\f";
    }

    /**
     * Lookup table for fast indenting.
     */
    private static final String[] INDENT_LEVELS = new String[17];

    static {
        final StringBuilder buf = new StringBuilder();
        for (int i = 0; i < INDENT_LEVELS.length; i++) {
            INDENT_LEVELS[i] = buf.toString();
            buf.append(' ');
        }
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Constructor.
     */
    private JSONUtils() {
        // Cannot be constructed
    }

    static void escapeJSONString(final String unsafeStr, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String escapeJSONString(final String unsafeStr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static void indent(final int depth, final int indentWidth, final StringBuilder buf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static Object getFieldValue(final Object containingObj, final Field field) throws IllegalArgumentException, IllegalAccessException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static boolean isBasicValueType(final Class<?> cls) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static boolean isBasicValueType(final Type type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static boolean isBasicValueType(final Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static boolean isCollectionOrArray(final Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    static Class<?> getRawType(final Type type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static boolean fieldIsSerializable(final Field field, final boolean onlySerializePublicFields, final ReflectionUtils reflectionUtils) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
