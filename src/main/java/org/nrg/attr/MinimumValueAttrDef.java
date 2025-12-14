/*
 * ExtAttr: org.nrg.attr.MinimumValueAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Map;
import java.util.stream.Stream;


public class MinimumValueAttrDef<S,V,A extends Comparable<A>> extends AbstractExtAttrDef<S,V,A> {
    private final EvaluableAttrDef<S,V,A> base;
    
    public MinimumValueAttrDef(final EvaluableAttrDef<S,V,A> base) {
        super(base.getName(), base.getAttrs());
        this.base = base;
    }
    
    public static <S,V,A extends Comparable<A>> MinimumValueAttrDef<S,V,A> wrap(final EvaluableAttrDef<S,V,A> base) {
        return new MinimumValueAttrDef<>(base);
    }
    
    /**
     * {@inheritDoc}
     */
    public A identity() { return base.identity(); }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public A accumulate(final A a, final Map<? extends S,? extends V> m) throws ExtAttrException {
        final A v = base.accumulate(base.identity(), m);
        return null != a &&  a.compareTo(v) <= 0 ? a : v;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public A combine(final A a1, final A a2) {
        return null != a1 && a1.compareTo(a2) <= 0 ? a1 : a2;
    }

    /**
     * {@inheritDoc}
     */
    public Stream<ExtAttrValue> apply(final A a) throws ExtAttrException {
        return base.apply(a);
    }
}
