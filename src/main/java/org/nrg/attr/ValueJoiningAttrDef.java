/*
 * ExtAttr: org.nrg.attr.ValueJoiningAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;


/**
 * Wrapper attribute that joins the text values of the contained attribute,
 * using the provided separator.
 *
 */
public class ValueJoiningAttrDef<S,V,A> extends AbstractExtAttrDef<S,V,Set<A>> {
    public static <S,V,A> ValueJoiningAttrDef<S,V,A>
    wrap(final EvaluableAttrDef<S,V,A> base, final String separator) {
        return new ValueJoiningAttrDef<>(base, separator);
    }

    private final EvaluableAttrDef<S,V,A> base;
    private final String separator;

    public ValueJoiningAttrDef(final EvaluableAttrDef<S,V,A> base, final String separator) {
        super(base.getName(), base.getAttrs());
        this.base = base;
        this.separator = separator;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final Set<A> as) throws ExtAttrException {
        // Build these imperatively because base.apply() may throw an exception
        final Set<String> ss = new LinkedHashSet<>();
        final Map<String,String> attrs = new LinkedHashMap<>();
        for (final A a : as) {
            base.apply(a)
                    .forEach(v -> {
                        ss.add(v.getText());
                        attrs.putAll(v.getAttrs());
                    });
        }
        return Stream.of(new BasicExtAttrValue(base.getName(), String.join(separator, ss), attrs));
    }

    /**
     * {@inheritDoc}
     */
    public Set<A> accumulate(final Set<A> a, final Map<? extends S,? extends V> m)
            throws ExtAttrException {
        final Set<A> anew = a instanceof LinkedHashSet ? a : new LinkedHashSet<>(a);
        final A va = base.accumulate(base.identity(), m);
        if (null != va) {
            anew.add(va);
        }
        return anew;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<A> combine(final Set<A> a1, final Set<A> a2) {
        final Set<A> anew = a1 instanceof LinkedHashSet ? a1 : new LinkedHashSet<>(a1);
        anew.addAll(a2);
        return anew;
    }

    /**
     * {@inheritDoc}
     */
    public Set<A> identity() { return new LinkedHashSet<>(); }
}
