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
package nonapi.io.github.classgraph.concurrency;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CountDownLatch;
import nonapi.io.github.classgraph.utils.LogNode;

/**
 * A map from keys to singleton instances. Allows you to create object instance singletons and add them to a
 * {@link ConcurrentMap} on demand, based on a key value. Works the same as
 * {@code concurrentMap.computeIfAbsent(key, key -> newInstance(key))}, except that it also works on JDK 7.
 *
 * @param <K>
 *            The key type.
 * @param <V>
 *            The value type.
 * @param <E>
 *            the element type
 */
public abstract class SingletonMap<K, V, E extends Exception> {

    /**
     * The map.
     */
    private final ConcurrentMap<K, SingletonHolder<V>> map = new ConcurrentHashMap<>();

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Thrown when {@link SingletonMap#newInstance(Object, LogNode)} returns null.
     */
    public static class NullSingletonException extends Exception {

        /**
         * serialVersionUID.
         */
        static final long serialVersionUID = 1L;

        /**
         * Constructor.
         *
         * @param <K>
         *            the key type
         * @param key
         *            the key
         */
        public <K> NullSingletonException(final K key) {
            super("newInstance returned null for key " + key);
        }
    }

    /**
     * Thrown when {@link SingletonMap#newInstance(Object, LogNode)} throws an exception.
     */
    public static class NewInstanceException extends Exception {

        /**
         * serialVersionUID.
         */
        static final long serialVersionUID = 1L;

        /**
         * Constructor.
         *
         * @param <K>
         *            the key type
         * @param key
         *            the key
         * @param t
         *            the Throwable that was thrown
         */
        public <K> NewInstanceException(final K key, final Throwable t) {
            super("newInstance threw an exception for key " + key + " : " + t, t);
        }
    }

    // -------------------------------------------------------------------------------------------------------------
    /**
     * Wrapper to allow an object instance to be put into a ConcurrentHashMap using putIfAbsent() without requiring
     * the instance to be initialized first, so that putIfAbsent can be performed without wrapping it with a
     * synchronized lock, and so that initialization work is not wasted if an object is already in the map for the
     * key.
     *
     * @param <V>
     *            the singleton type
     */
    private static class SingletonHolder<V> {

        /**
         * The singleton.
         */
        @SuppressWarnings("null")
        private volatile V singleton;

        /**
         * Whether or not the singleton has been initialized (the count will have reached 0 if so).
         */
        private final CountDownLatch initialized = new CountDownLatch(1);

        void set(final V singleton) throws IllegalArgumentException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        V get() throws InterruptedException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Construct a new singleton instance.
     *
     * @param key
     *            The key for the singleton.
     * @param log
     *            The log.
     * @return The singleton instance. This method must either return a non-null value, or throw an exception of
     *         type E.
     * @throws E
     *             If something goes wrong while instantiating the new object instance.
     * @throws InterruptedException
     *             if the thread was interrupted while instantiating the singleton.
     */
    public abstract V newInstance(K key, LogNode log) throws E, InterruptedException;

    /**
     * Create a new instance.
     *
     * @param <V>
     *            The instance type.
     */
    @FunctionalInterface
    public interface NewInstanceFactory<V, E extends Exception> {

        /**
         * Create a new instance.
         *
         * @return The new instance.
         */
        public V newInstance() throws E, InterruptedException;
    }

    public V get(final K key, final LogNode log, final NewInstanceFactory<V, E> newInstanceFactory) throws E, InterruptedException, NullSingletonException, NewInstanceException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public V get(final K key, final LogNode log) throws E, InterruptedException, NullSingletonException, NewInstanceException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<V> values() throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEmpty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Entry<K, V>> entries() throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @SuppressWarnings("null")
    public V remove(final K key) throws InterruptedException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clear() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
