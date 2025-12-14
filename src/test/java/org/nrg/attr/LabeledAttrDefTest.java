/*
 * ExtAttr: org.nrg.attr.LabeledAttrDefTest
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Collections;
import java.util.List;

import org.junit.Test;

import com.google.common.collect.ImmutableMap;


public class LabeledAttrDefTest {
    /**
     * Test method for {@link org.nrg.attr.ExtAttrDefString.Labeled#convert(java.util.Map)}.
     */
    @Test
    public final void testLabeledConvert() throws ExtAttrException {
        final EvaluableAttrDef<NativeAttr,String,?> twa =
                new TextWithAttrsAttrDef<NativeAttr,String>("attributes", NativeAttr.A,
                        ImmutableMap.of("B", NativeAttr.B, "C", NativeAttr.C), false,
                        Collections.<NativeAttr>emptySet());
        final EvaluableAttrDef<NativeAttr,String,?> labeled = LabeledAttrDef.create(twa, "main", "A");
        final List<ExtAttrValue> vals = labeled.reduce(ExtAttrDefTest.valslist.stream()).toList();
        assertEquals(1, vals.size());
        final ExtAttrValue val = vals.getFirst();
        assertEquals(ExtAttrDefTest.A_VALUE, val.getText());
        assertEquals("A", val.getAttrs().get("main"));
        assertEquals(ExtAttrDefTest.B_VALUE, val.getAttrs().get("B"));
        assertEquals(ExtAttrDefTest.C_VALUE, val.getAttrs().get("C"));
        assertNull(val.getAttrs().get("D"));
    }
}
