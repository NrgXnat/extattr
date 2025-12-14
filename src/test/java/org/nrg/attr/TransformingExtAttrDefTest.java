/*
 * ExtAttr: org.nrg.attr.TransformingExtAttrDefTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.google.common.collect.ImmutableMap;

import java.util.List;
import java.util.function.Function;


public class TransformingExtAttrDefTest {

    private static Function<ExtAttrValue,ExtAttrValue> mapEAVal(final String k, final String v) {
        return eav -> k.equals(eav.getText()) ? new BasicExtAttrValue(eav.getName(), v, eav.getAttrs()) : eav;
    }
    
    private static Function<String,String> mapString(final String k, final String v) {
        return v_ -> k.equals(v_) ? v : v_;
    }
    
    /**
     * Test method for {@link org.nrg.attr.TransformingExtAttrDef#wrap(org.nrg.attr.EvaluableAttrDef, com.google.common.base.Function)}.
     */
    @Test
    public void testWrapEvaluableAttrDefOfSVAFunctionOfExtAttrValueExtAttrValue() throws ExtAttrException {
        final EvaluableAttrDef<NativeAttr,?,?> a = new ConstantAttrDef<NativeAttr>("foo", "bar");
        final EvaluableAttrDef<NativeAttr,?,?> a1 = TransformingExtAttrDef.wrap(a, mapEAVal("bar", "baz"));
        final List<String> a1vals = a1.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a1vals.size());
        assertEquals("baz", a1vals.getFirst());
        final EvaluableAttrDef<NativeAttr,?,?> a2 = TransformingExtAttrDef.wrap(a, mapEAVal("baz", "yak"));
        final List<String> a2vals = a2.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a2vals.size());
        assertEquals("bar", a2vals.getFirst());
    }

    /**
     * Test method for {@link org.nrg.attr.TransformingExtAttrDef#wrapTextFunction(org.nrg.attr.EvaluableAttrDef, com.google.common.base.Function)}.
     */
    @Test
    public void testWrapTextFunction() throws ExtAttrException {
        final EvaluableAttrDef<NativeAttr,?,?> a = new ConstantAttrDef<NativeAttr>("foo", "bar");
        final EvaluableAttrDef<NativeAttr,?,?> a1 = TransformingExtAttrDef.wrapTextFunction(a, mapString("bar", "baz"));
        final List<String> a1vals = a1.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a1vals.size());
        assertEquals("baz", a1vals.getFirst());
        final EvaluableAttrDef<NativeAttr,?,?> a2 = TransformingExtAttrDef.wrapTextFunction(a, mapString("baz", "yak"));
        final List<String> a2vals = a2.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a2vals.size());
        assertEquals("bar", a2vals.getFirst());
    }

    /**
     * Test method for {@link org.nrg.attr.TransformingExtAttrDef#wrapTextMap(org.nrg.attr.EvaluableAttrDef, java.util.Map)}.
     */
    @Test
    public void testWrapTextMap() throws ExtAttrException {
        final EvaluableAttrDef<NativeAttr,?,?> a = new ConstantAttrDef<NativeAttr>("foo", "bar");
        final EvaluableAttrDef<NativeAttr,?,?> a1 = TransformingExtAttrDef.wrapTextMap(a, ImmutableMap.of("bar", "baz"));
        final List<String> a1vals = a1.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a1vals.size());
        assertEquals("baz", a1vals.getFirst());
        final EvaluableAttrDef<NativeAttr,?,?> a2 = TransformingExtAttrDef.wrapTextMap(a, ImmutableMap.of("baz", "yak"));
        final List<String> a2vals = a2.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a2vals.size());
        assertEquals("bar", a2vals.getFirst());
    }

    /**
     * Test method for {@link org.nrg.attr.TransformingExtAttrDef#wrap(org.nrg.attr.EvaluableAttrDef, java.lang.String, java.lang.String)}.
     */
    @Test
    public void testWrapEvaluableAttrDefOfSVAStringString() throws ExtAttrException {
        final EvaluableAttrDef<NativeAttr,?,?> a = new ConstantAttrDef<NativeAttr>("foo", "bar");
        final EvaluableAttrDef<NativeAttr,?,?> a1 = TransformingExtAttrDef.wrap(a, "bar", "baz");
        final List<String> a1vals = a1.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a1vals.size());
        assertEquals("baz", a1vals.getFirst());
        final EvaluableAttrDef<NativeAttr,?,?> a2 = TransformingExtAttrDef.wrap(a, "baz", "yak");
        final List<String> a2vals = a2.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a2vals.size());
        assertEquals("bar", a2vals.getFirst());
    }

    /**
     * Test method for {@link org.nrg.attr.TransformingExtAttrDef#wrap(org.nrg.attr.EvaluableAttrDef, java.lang.String, java.lang.String, java.lang.String, java.lang.String)}.
     */
    @Test
    public void testWrapEvaluableAttrDefOfSVAStringStringStringString()throws ExtAttrException {
        final EvaluableAttrDef<NativeAttr,?,?> a = new ConstantAttrDef<NativeAttr>("foo", "bar");
        final EvaluableAttrDef<NativeAttr,?,?> b = new ConstantAttrDef<NativeAttr>("foo", "ack");
        final EvaluableAttrDef<NativeAttr,?,?> a1 = TransformingExtAttrDef.wrap(a, "bar", "baz", "ack", "thpthpppt");
        final List<String> a1vals = a1.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a1vals.size());
        assertEquals("baz", a1vals.getFirst());
        final EvaluableAttrDef<NativeAttr,?,?> b1 = TransformingExtAttrDef.wrap(b, "bar", "baz", "ack", "thpthpppt");
        final List<String> b1vals = b1.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, b1vals.size());
        assertEquals("thpthpppt", b1vals.getFirst());
        final EvaluableAttrDef<NativeAttr,?,?> a2 = TransformingExtAttrDef.wrap(a, "baz", "yak", "ack", "thpthpppt");
        final List<String> a2vals = a2.apply(null).map(ExtAttrValue::getText).toList();
        assertEquals(1, a2vals.size());
        assertEquals("bar", a2vals.getFirst());
    }
}
