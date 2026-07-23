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
package nonapi.io.github.classgraph.reflection;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.Callable;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassGraph.CircumventEncapsulationMethod;

/**
 * Reflection utility methods that can be used by ClassLoaderHandlers.
 */
public final class ReflectionUtils {

    /**
     * The reflection driver to use.
     */
    public ReflectionDriver reflectionDriver;

    private Class<?> accessControllerClass;

    private Class<?> privilegedActionClass;

    private Method accessControllerDoPrivileged;

    /**
     * Call this if you change the value of {@link ClassGraph#CIRCUMVENT_ENCAPSULATION}.
     */
    public ReflectionUtils() {
        if (ClassGraph.CIRCUMVENT_ENCAPSULATION == CircumventEncapsulationMethod.NARCISSUS) {
            try {
                reflectionDriver = new NarcissusReflectionDriver();
            } catch (final Throwable t) {
                System.err.println("Could not load Narcissus reflection driver: " + t);
                // Fall back to standard reflection driver
            }
        }
        if (reflectionDriver == null) {
            reflectionDriver = new StandardReflectionDriver();
        }
        try {
            accessControllerClass = reflectionDriver.findClass("java.security.AccessController");
            privilegedActionClass = reflectionDriver.findClass("java.security.PrivilegedAction");
            accessControllerDoPrivileged = reflectionDriver.findMethod(accessControllerClass, null, "doPrivileged", privilegedActionClass);
        } catch (final Throwable t) {
            // Ignore
        }
    }

    public Object getFieldVal(final boolean throwException, final Object obj, final Field field) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object getFieldVal(final boolean throwException, final Object obj, final String fieldName) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object getStaticFieldVal(final boolean throwException, final Class<?> cls, final String fieldName) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object invokeMethod(final boolean throwException, final Object obj, final String methodName) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object invokeMethod(final boolean throwException, final Object obj, final String methodName, final Class<?> argType, final Object param) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object invokeStaticMethod(final boolean throwException, final Class<?> cls, final String methodName) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object invokeStaticMethod(final boolean throwException, final Class<?> cls, final String methodName, final Class<?> argType, final Object param) throws IllegalArgumentException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Class<?> classForNameOrNull(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Method staticMethodForNameOrNull(final String className, final String staticMethodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // -------------------------------------------------------------------------------------------------------------
    private class PrivilegedActionInvocationHandler<T> implements InvocationHandler {

        private final Callable<T> callable;

        public PrivilegedActionInvocationHandler(final Callable<T> callable) {
            this.callable = callable;
        }

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T doPrivileged(final Callable<T> callable) throws Throwable {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
