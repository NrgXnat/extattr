/*
 * ExtAttr: org.nrg.attr.ValueJoiningAttrDefTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2025, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ValueJoiningAttrDefTest {

    enum TestAttr { A }

    @Test
    public void testAccumulateWithUnmodifiableSet() throws ExtAttrException {
        final SingleValueTextAttr<TestAttr> base =
            new SingleValueTextAttr<>("base", TestAttr.A);
        final ValueJoiningAttrDef<TestAttr, Object, String> def =
            new ValueJoiningAttrDef<>(base, ",");

        final Map<TestAttr, Object> m1 = Map.of(TestAttr.A, "value1");

        // accumulate() should not modify the identity (empty set)
        final Set<String> result = def.accumulate(def.identity(), m1);

        assertNotNull(result);
        assertTrue(result.contains("value1"));
    }

    @Test
    public void testCombineWithUnmodifiableSets() throws ExtAttrException {
        final SingleValueTextAttr<TestAttr> base =
            new SingleValueTextAttr<>("base", TestAttr.A);
        final ValueJoiningAttrDef<TestAttr, Object, String> def =
            new ValueJoiningAttrDef<>(base, ",");

        final Set<String> a1 = Set.of("value1");
        final Set<String> a2 = Set.of("value2");

        // combine() should not modify a1
        final Set<String> result = def.combine(a1, a2);

        assertNotNull(result);
        assertTrue(result.contains("value1"));
        assertTrue(result.contains("value2"));
    }
}
