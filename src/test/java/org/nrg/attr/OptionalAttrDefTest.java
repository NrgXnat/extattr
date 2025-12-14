/*
 * ExtAttr: org.nrg.attr.OptionalAttrDefTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.Test;


public class OptionalAttrDefTest {
    private final EvaluableAttrDef<String,Object,String> base = new SingleValueTextAttr<String>("foo", "bar");
    private final Map<String,String> VALUE_BAZ = Collections.singletonMap("bar", "baz");
    private final Map<String,String> VALUE_YAK = Collections.singletonMap("bar", "yak");
    private final Map<String,String> NO_VALUE = Collections.singletonMap("foo", "bar");
    private final String YAYAYA = "ya ya ya";

    /**
     * Test method for {@link org.nrg.attr.OptionalAttrDef#wrap(org.nrg.attr.EvaluableAttrDef)}.
     * @throws ExtAttrException 
     */
    @Test
    public void testWrap() throws ExtAttrException {
        final EvaluableAttrDef<String,Object,String> opt = OptionalAttrDef.wrap(base);

        final List<ExtAttrValue> vals = opt.reduce(Stream.of(VALUE_BAZ)).toList();
        assertEquals(1, vals.size());
        assertEquals("foo", vals.getFirst().getName());
        assertEquals("baz", vals.getFirst().getText());
    }

    /**
     * Test method for {@link org.nrg.attr.OptionalAttrDef#apply(java.lang.Object)}.
     */
    @Test
    public void testApplyValid() throws ExtAttrException {
        final EvaluableAttrDef<String,Object,String> opt = OptionalAttrDef.wrap(base);
        final List<ExtAttrValue> vals = opt.apply(YAYAYA).toList();
        assertEquals(1, vals.size());
        assertEquals("foo", vals.getFirst().getName());
        assertEquals(YAYAYA, vals.getFirst().getText());
    }

    /**
     * Test method for {@link org.nrg.attr.OptionalAttrDef#apply(java.lang.Object)}.
     */
    @Test
    public void testApplyNull() throws ExtAttrException {
        final EvaluableAttrDef<String,Object,String> opt = OptionalAttrDef.wrap(base);
        assertTrue(opt.apply(null).findAny().isEmpty());
    }

    /**
     * Test method for {@link org.nrg.attr.OptionalAttrDef#accumulate(java.lang.Object, java.util.Map)}.
     */
    @Test
    public void testAccumulateValid() throws ExtAttrException {
        final EvaluableAttrDef<String,Object,String> opt = OptionalAttrDef.wrap(base);
        final String a0 = opt.accumulate(null, VALUE_YAK);
        assertEquals("yak", a0);

        final String a1 = opt.accumulate(a0, VALUE_YAK);
        assertEquals("yak", a1);
        
        final String a2 = opt.accumulate(a1, NO_VALUE);
        assertEquals("yak", a2);
    }

    /**
     * Test method for {@link org.nrg.attr.OptionalAttrDef#accumulate(java.lang.Object, java.util.Map)}.
     */
    @Test
    public void testAccumulateConflict() throws ExtAttrException {
        final EvaluableAttrDef<String,Object,String> opt = OptionalAttrDef.wrap(base);
        final String a0 = opt.accumulate(null, VALUE_YAK);
        assertEquals("yak", a0);

        final String a1 = opt.accumulate(a0, VALUE_BAZ);
        assertEquals("yak", a1);
    }    

    /**
     * Test method for {@link org.nrg.attr.OptionalAttrDef#identity()}.
     */
    @Test
    public void testIdentity() {
        final EvaluableAttrDef<String,Object,String> opt = OptionalAttrDef.wrap(base);
        assertEquals(base.identity(), opt.identity());
    }
}
