/*
 * ExtAttr: org.nrg.attr.MaximumValueAttrDefTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;

import org.junit.Test;


public class MaximumValueAttrDefTest {
    private final EvaluableAttrDef<String,?,Integer> base = new IntegerExtAttrDef<String>("attr", "key");
    
    /**
     * Test method for {@link org.nrg.attr.MaximumValueAttrDef#wrap(org.nrg.attr.EvaluableAttrDef)}.
     */
    @Test
    public void testWrap() {
        final MaximumValueAttrDef<String,?,Integer> min = MaximumValueAttrDef.wrap(base);
        assertTrue(min instanceof ExtAttrDef<?>);
    }

    /**
     * Test method for {@link org.nrg.attr.MaximumValueAttrDef#identity()}.
     */
    @Test
    public void testIdentity() {
        final MaximumValueAttrDef<String,?,Integer> min = MaximumValueAttrDef.wrap(base);
        assertEquals(base.identity(), min.identity());
    }

    /**
     * Test method for {@link org.nrg.attr.MaximumValueAttrDef#accumulate(java.lang.Comparable, java.util.Map)}.
     */
    @Test
    public void testAccumulate() throws ExtAttrException {
        @SuppressWarnings("unchecked")
        final MaximumValueAttrDef<String,Integer,Integer> min = (MaximumValueAttrDef<String,Integer,Integer>)MaximumValueAttrDef.wrap(base);
        assertNull(min.accumulate(null, Collections.singletonMap("nokey", 3)));
        assertEquals(Integer.valueOf(3), min.accumulate(null, Collections.singletonMap("key", 3)));
        assertEquals(Integer.valueOf(3), min.accumulate(3, Collections.singletonMap("key", 2)));
        assertEquals(Integer.valueOf(4), min.accumulate(3, Collections.singletonMap("key", 4)));
    }

    /**
     * Test method for {@link org.nrg.attr.MaximumValueAttrDef#apply(java.lang.Comparable)}.
     */
    @Test
    public void testApply() throws ExtAttrException {
        final MaximumValueAttrDef<String,?,Integer> min = MaximumValueAttrDef.wrap(base);
        final List<ExtAttrValue> vs = min.apply(-2).toList();
        assertEquals(1, vs.size());
        assertEquals(Integer.valueOf(-2), Integer.valueOf(vs.getFirst().getText()));
    }

}
