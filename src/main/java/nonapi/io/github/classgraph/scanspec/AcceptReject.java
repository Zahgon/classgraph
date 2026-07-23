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
package nonapi.io.github.classgraph.scanspec;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import nonapi.io.github.classgraph.utils.CollectionUtils;
import nonapi.io.github.classgraph.utils.FastPathResolver;
import nonapi.io.github.classgraph.utils.FileUtils;
import nonapi.io.github.classgraph.utils.JarUtils;

/**
 * A class storing accept or reject criteria.
 */
public abstract class AcceptReject {

    /**
     * Accepted items (whole-string match).
     */
    protected Set<String> accept;

    /**
     * Rejected items (whole-string match).
     */
    protected Set<String> reject;

    /**
     * Accepted items (prefix match), as a set.
     */
    protected Set<String> acceptPrefixesSet;

    /**
     * Accepted items (prefix match), as a sorted list.
     */
    protected List<String> acceptPrefixes;

    /**
     * Rejected items (prefix match).
     */
    protected List<String> rejectPrefixes;

    /**
     * Accept glob strings. (Serialized to JSON, for logging purposes.)
     */
    protected Set<String> acceptGlobs;

    /**
     * Reject glob strings. (Serialized to JSON, for logging purposes.)
     */
    protected Set<String> rejectGlobs;

    /**
     * Accept regexp patterns. (Not serialized to JSON.)
     */
    protected transient List<Pattern> acceptPatterns;

    /**
     * Reject regexp patterns. (Not serialized to JSON.)
     */
    protected transient List<Pattern> rejectPatterns;

    /**
     * The separator character.
     */
    protected char separatorChar;

    /**
     * Deserialization constructor.
     */
    public AcceptReject() {
    }

    /**
     * Constructor for deserialization.
     *
     * @param separatorChar
     *            the separator char
     */
    public AcceptReject(final char separatorChar) {
        this.separatorChar = separatorChar;
    }

    /**
     * Accept/reject for prefix strings.
     */
    public static class AcceptRejectPrefix extends AcceptReject {

        /**
         * Deserialization constructor.
         */
        public AcceptRejectPrefix() {
            super();
        }

        /**
         * Instantiate a new accept/reject for prefix strings.
         *
         * @param separatorChar
         *            the separator char
         */
        public AcceptRejectPrefix(final char separatorChar) {
            super(separatorChar);
        }

        @Override
        public void addToAccept(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void addToReject(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isAcceptedAndNotRejected(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isAccepted(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean acceptHasPrefix(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isRejected(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Accept/reject for whole-strings matches.
     */
    public static class AcceptRejectWholeString extends AcceptReject {

        /**
         * Deserialization constructor.
         */
        public AcceptRejectWholeString() {
            super();
        }

        /**
         * Instantiate a new accept/reject for whole-string matches.
         *
         * @param separatorChar
         *            the separator char
         */
        public AcceptRejectWholeString(final char separatorChar) {
            super(separatorChar);
        }

        @Override
        public void addToAccept(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void addToReject(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isAcceptedAndNotRejected(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isAccepted(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean acceptHasPrefix(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isRejected(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Accept/reject for leaf matches.
     */
    public static class AcceptRejectLeafname extends AcceptRejectWholeString {

        /**
         * Deserialization constructor.
         */
        public AcceptRejectLeafname() {
            super();
        }

        /**
         * Instantiates a new accept/reject for leaf matches.
         *
         * @param separatorChar
         *            the separator char
         */
        public AcceptRejectLeafname(final char separatorChar) {
            super(separatorChar);
        }

        @Override
        public void addToAccept(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void addToReject(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isAcceptedAndNotRejected(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isAccepted(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean acceptHasPrefix(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean isRejected(final String str) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Add to the accept.
     *
     * @param str
     *            The string to accept.
     */
    public abstract void addToAccept(final String str);

    /**
     * Add to the reject.
     *
     * @param str
     *            The string to reject.
     */
    public abstract void addToReject(final String str);

    /**
     * Check if a string is accepted and not rejected.
     *
     * @param str
     *            The string to test.
     * @return true if the string is accepted and not rejected.
     */
    public abstract boolean isAcceptedAndNotRejected(final String str);

    /**
     * Check if a string is accepted.
     *
     * @param str
     *            The string to test.
     * @return true if the string is accepted.
     */
    public abstract boolean isAccepted(final String str);

    /**
     * Check if a string is a prefix of an accepted string.
     *
     * @param str
     *            The string to test.
     * @return true if the string is a prefix of an accepted string.
     */
    public abstract boolean acceptHasPrefix(final String str);

    /**
     * Check if a string is rejected.
     *
     * @param str
     *            The string to test.
     * @return true if the string is rejected.
     */
    public abstract boolean isRejected(final String str);

    public static String normalizePath(final String path) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String normalizePackageOrClassName(final String packageOrClassName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String pathToPackageName(final String path) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String packageNameToPath(final String packageName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String classNameToClassfilePath(final String className) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Pattern globToPattern(final String glob, final boolean simpleGlob) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Check if a string matches one of the patterns in the provided list.
     *
     * @param str
     *            the string to test
     * @param patterns
     *            the patterns
     * @return true, if successful
     */
    private static boolean matchesPatternList(final String str, final List<Pattern> patterns) {
        if (patterns != null) {
            for (final Pattern pattern : patterns) {
                if (pattern.matcher(str).matches()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean acceptIsEmpty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean rejectIsEmpty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean acceptAndRejectAreEmpty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSpecificallyAcceptedAndNotRejected(final String str) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSpecificallyAccepted(final String str) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void sortPrefixes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Quote list.
     *
     * @param coll
     *            the coll
     * @param buf
     *            the buf
     */
    private static void quoteList(final Collection<String> coll, final StringBuilder buf) {
        buf.append('[');
        boolean first = true;
        for (final String item : coll) {
            if (first) {
                first = false;
            } else {
                buf.append(", ");
            }
            buf.append('"');
            for (int i = 0; i < item.length(); i++) {
                final char c = item.charAt(i);
                if (c == '"') {
                    buf.append("\\\"");
                } else {
                    buf.append(c);
                }
            }
            buf.append('"');
        }
        buf.append(']');
    }

    /* (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
