/*
 * ExtAttr: org.nrg.attr.TextWithAttrsAttrDefTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2025, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class TextWithAttrsAttrDefTest {

    enum TestAttr { A, B, C }

    @Test
    public void testAccumulateWithUnmodifiableMap() throws ExtAttrException {
        final TextWithAttrsAttrDef<TestAttr, String> def =
            new TextWithAttrsAttrDef<>("test", TestAttr.A,
                new String[]{"b", "c"},
                new TestAttr[]{TestAttr.B, TestAttr.C},
                true);

        // Map.of() creates unmodifiable map
        final Map<TestAttr, String> m1 = Map.of(TestAttr.A, "aval", TestAttr.B, "bval");

        // accumulate() should not modify the identity (empty map)
        final Map<TestAttr, String> result = def.accumulate(def.identity(), m1);

        assertNotNull(result);
        assertEquals("aval", result.get(TestAttr.A));
        assertEquals("bval", result.get(TestAttr.B));
    }

    @Test
    public void testCombineWithUnmodifiableMaps() throws ExtAttrException {
        final TextWithAttrsAttrDef<TestAttr, String> def =
            new TextWithAttrsAttrDef<>("test", TestAttr.A,
                new String[]{"b"},
                new TestAttr[]{TestAttr.B},
                true);

        // Both accumulators have the same keys with same values
        final Map<TestAttr, String> a1 = Map.of(TestAttr.A, "aval", TestAttr.B, "bval");
        final Map<TestAttr, String> a2 = Map.of(TestAttr.A, "aval", TestAttr.B, "bval");

        // combine() should not modify a1
        final Map<TestAttr, String> result = def.combine(a1, a2);

        assertNotNull(result);
        assertEquals("aval", result.get(TestAttr.A));
        assertEquals("bval", result.get(TestAttr.B));
    }
}
