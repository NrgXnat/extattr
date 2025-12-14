/*
 * ExtAttr: org.nrg.attr.TransformingExtAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableMap;


public class TransformingExtAttrDef<S,V,A> extends AbstractExtAttrDef<S,V,A> {
    private final EvaluableAttrDef<S,V,A> base;
    private final Function<ExtAttrValue,ExtAttrValue> f;

    public TransformingExtAttrDef(final EvaluableAttrDef<S,V,A> base, Function<ExtAttrValue,ExtAttrValue> f) {
        super(base.getName(), base.getAttrs());
        this.base = base;
        this.f = f;
    }

    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base, final Function<ExtAttrValue,ExtAttrValue> f) {
        return new TransformingExtAttrDef<S,V,A>(base, f);
    }

    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrapTextFunction(final EvaluableAttrDef<S,V,A> base, final Function<String,String> f) {
        return new TransformingExtAttrDef<S,V,A>(base, new Function<ExtAttrValue,ExtAttrValue>() {
            public ExtAttrValue apply(final ExtAttrValue v) {
                return new BasicExtAttrValue(v.getName(), f.apply(v.getText()), v.getAttrs());
            }
        });
    }
    
    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrapTextMap(final EvaluableAttrDef<S,V,A> base, final Map<String,String> m) {
        return wrapTextFunction(base, new Function<String,String>() {
            public String apply(final String k) {
                return m.containsKey(k) ? m.get(k) : k;
            }
        });
    }
    
    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base, final String k, final String v) {
        return wrapTextFunction(base, k_ -> Objects.equals(k_, k) ? v : k_);
    }
    
    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base,
            final String k1, final String v1,
            final String k2, final String v2) {
        return wrapTextMap(base, ImmutableMap.of(k1, v1, k2, v2));
    }

    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base,
            final String k1, final String v1,
            final String k2, final String v2,
            final String k3, final String v3) {
        return wrapTextMap(base, ImmutableMap.of(k1, v1, k2, v2, k3, v3));
    }

    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base,
            final String k1, final String v1,
            final String k2, final String v2,
            final String k3, final String v3,
            final String k4, final String v4) {
        return wrapTextMap(base, ImmutableMap.of(k1, v1, k2, v2, k3, v3, k4, v4));
    }

    public static <S,V,A> TransformingExtAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base,
            final String k1, final String v1,
            final String k2, final String v2,
            final String k3, final String v3,
            final String k4, final String v4,
            final String k5, final String v5) {
        return wrapTextMap(base, ImmutableMap.of(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5));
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
    public A combine(final A a1, final A a2) throws ExtAttrException {
        return base.combine(a1, a2);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final A a) throws ExtAttrException {
        return base.apply(a).map(f);
    }
}
