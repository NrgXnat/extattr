/*
 * ExtAttr: org.nrg.attr.MultiplexTextAttrDefTest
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

public class MultiplexTextAttrDefTest {

    enum TestAttr { A, B }

    @Test
    public void testAccumulateWithUnmodifiableMap() throws ExtAttrException {
        final MultiplexTextAttrDef<TestAttr, String> def =
            new MultiplexTextAttrDef<>("test", "%s", TestAttr.B, TestAttr.A);

        final Map<TestAttr, String> m1 = Map.of(TestAttr.A, "index1", TestAttr.B, "value1");

        // accumulate() should not modify the identity (empty map)
        final Map<String, String> result = def.accumulate(def.identity(), m1);

        assertNotNull(result);
        assertEquals("value1", result.get("index1"));
    }

    @Test
    public void testCombineWithUnmodifiableMaps() throws ExtAttrException {
        final MultiplexTextAttrDef<TestAttr, String> def =
            new MultiplexTextAttrDef<>("test", "%s", TestAttr.B, TestAttr.A);

        // Create two accumulators with different indices
        final Map<String, String> a1 = Map.of("index1", "value1");
        final Map<String, String> a2 = Map.of("index2", "value2");

        // combine() should not modify a1
        final Map<String, String> result = def.combine(a1, a2);

        assertNotNull(result);
        assertEquals("value1", result.get("index1"));
        assertEquals("value2", result.get("index2"));
    }
}
