/*
 * ExtAttr: org.nrg.attr.KeyValueAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;


public class KeyValueAttrDef<S,V,A> extends AbstractExtAttrDef<S,V,A> {
    private final EvaluableAttrDef<S,V,A> base;
    
    public KeyValueAttrDef(final String name, final EvaluableAttrDef<S,V,A> base) {
        super(name, base.getAttrs());
        this.base = base;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public A identity() { return base.identity(); }

    /**
     * {@inheritDoc}
     */
    @Override
    public A accumulate(final A a, final Map<? extends S,? extends V> m) throws ExtAttrException {
        return base.accumulate(a, m);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public A combine(A a1, A a2) throws ExtAttrException {
        return base.combine(a1, a2);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final A a) throws ExtAttrException {
        return StreamSupport.stream(base.apply(a).spliterator(), false)
            .map(v -> new BasicExtAttrValue(getName(), v.getText(),
                    Collections.singletonMap("name", v.getName())))
                .map(ExtAttrValue.class::cast);
    }
    
    public static <S,V,A> KeyValueAttrDef<S,V,A> wrap(final String name, final EvaluableAttrDef<S,V,A> base) {
        return new KeyValueAttrDef<>(name, base);
    }
    
    public static <S> KeyValueAttrDef<S,?,?> wrap(final String name, final ExtAttrDef<S> base) {
        return new KeyValueAttrDef<>(name, (EvaluableAttrDef<S,Object,Object>)base);
    }
}
