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
package nonapi.io.github.classgraph.types;

import nonapi.io.github.classgraph.json.JSONUtils;

/**
 * A generic PEG parser.
 */
public class Parser {

    /**
     * The string being parsed.
     */
    private final String string;

    /**
     * The current position.
     */
    private int position;

    /**
     * The token buffer.
     */
    private final StringBuilder token = new StringBuilder();

    /**
     * Extra parsing state.
     */
    private Object state;

    /**
     * How much context to show before the current position.
     */
    private static final int SHOW_BEFORE = 80;

    /**
     * How much context to show after the current position.
     */
    private static final int SHOW_AFTER = 80;

    /**
     * Construct a parser.
     *
     * @param string
     *            The string to parse.
     * @throws ParseException
     *             If the string was null.
     */
    public Parser(final String string) throws ParseException {
        if (string == null) {
            throw new ParseException(null, "Cannot parse null string");
        }
        this.string = string;
    }

    public String getPositionInfo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object setState(final Object state) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Object getState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public char getc() throws ParseException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void expect(final char expectedChar) throws ParseException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public char peek() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void peekExpect(final char expectedChar) throws ParseException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean peekMatches(final String strMatch) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void next() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void advance(final int numChars) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasMore() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getPosition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPosition(final int position) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CharSequence getSubsequence(final int startPosition, final int endPosition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSubstring(final int startPosition, final int endPosition) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void appendToToken(final String str) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void appendToToken(final char c) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void skipWhitespace() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String currToken() {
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
