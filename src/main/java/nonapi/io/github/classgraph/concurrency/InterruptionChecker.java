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

import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Check if this thread or any other thread that shares this InterruptionChecker instance has been interrupted or
 * has thrown an exception.
 */
public class InterruptionChecker {

    /**
     * Set to true when a thread is interrupted.
     */
    private final AtomicBoolean interrupted = new AtomicBoolean(false);

    /**
     * The first {@link ExecutionException} that was thrown.
     */
    private final //
    AtomicReference<ExecutionException> //
    thrownExecutionException = new AtomicReference<>();

    public void interrupt() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExecutionException(final ExecutionException executionException) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ExecutionException getExecutionException() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Throwable getCause(final Throwable throwable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean checkAndReturn() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void check() throws InterruptedException, ExecutionException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
