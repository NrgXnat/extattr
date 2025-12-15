/*
 * ExtAttr: org.nrg.attr.LabeledAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

public class LabeledAttrDef<S,V,A>
extends AbstractExtAttrDef<S,V,A> {
    private final EvaluableAttrDef<S,V,A> base;
    private final Map<String,String> labels;

    public LabeledAttrDef(final EvaluableAttrDef<S,V,A> base, final Map<String,String> labels) {
        super(base.getName(), base.getAttrs());
        this.base = base;
        this.labels = Map.copyOf(labels);
    }

    public static <S,V,A> LabeledAttrDef<S,V,A>
    create(final EvaluableAttrDef<S,V,A> base, final Map<String,String> labels) {
        return new LabeledAttrDef<>(base, labels);
    }

    public static <S,V,A> LabeledAttrDef<S,V,A>
    create(final EvaluableAttrDef<S,V,A> base, final String[] names, final String[] values) {
        return create(base, Utils.zipmap(names, values));
    }

    public static <S,V,A> LabeledAttrDef<S,V,A>
    create(final EvaluableAttrDef<S,V,A> base, final String name, final String value) {
        return create(base, Collections.singletonMap(name, value));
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
    public A accumulate(final A a, final Map<? extends S,? extends V> m)
            throws ExtAttrException {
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
        return base.apply(a)
                .map(v -> {
                    final Map<String,String> merged = new LinkedHashMap<>(labels);
                    merged.putAll(v.getAttrs());
                    return new BasicExtAttrValue(v.getName(), v.getText(), merged);
                })
                .map(ExtAttrValue.class::cast);
    }
}
