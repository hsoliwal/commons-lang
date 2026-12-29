/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.lang3.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.CharBuffer;

import org.junit.jupiter.api.Test;

/**
 * Tests slice bounds before {@link StrBuilder} changes its capacity or content.
 */
@Deprecated
class StrBuilderSliceTest {

    @Test
    void testAppendArrayRejectsOverflow() {
        final StrBuilder target = new StrBuilder("a");
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append(new char[] {'x', 'y'}, 1, Integer.MAX_VALUE));
        assertEquals("a", target.toString());
    }

    @Test
    void testAppendBufferRejectsOverflow() {
        final StrBuilder target = new StrBuilder("a");
        final CharBuffer source = CharBuffer.wrap(new char[] {'x', 'y', 'z'});
        source.position(1);
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append(source, 1, Integer.MAX_VALUE));
        assertEquals(1, source.position());
        assertEquals("a", target.toString());
    }

    @Test
    void testAppendTextRejectsOverflow() {
        final StrBuilder target = new StrBuilder("a");
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append("xy", 1, Integer.MAX_VALUE));
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append(new StringBuffer("xy"), 1, Integer.MAX_VALUE));
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append(new StringBuilder("xy"), 1, Integer.MAX_VALUE));
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append(new StrBuilder("xy"), 1, Integer.MAX_VALUE));
        assertEquals("a", target.toString());
    }

    @Test
    void testInsertRejectsOverflow() {
        final StrBuilder target = new StrBuilder("a");
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.insert(0, new char[] {'x', 'y'}, 1, Integer.MAX_VALUE));
        assertEquals("a", target.toString());
    }

    @Test
    void testSliceBoundaries() {
        final StrBuilder target = new StrBuilder("a");
        final char[] chars = {'x', 'y', 'z'};
        target.append(chars, 1, 2).append(chars, 3, 0).insert(1, chars, 2, 1);
        target.append(CharBuffer.wrap(chars), 1, 2).append("xyz", 3, 0);
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append(chars, -1, 0));
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.insert(0, chars, 1, -1));
        assertThrows(StringIndexOutOfBoundsException.class, () -> target.append("xyz", 2, 2));
        assertEquals("azyzyz", target.toString());
    }
}
