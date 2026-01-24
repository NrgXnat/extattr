/*
 * ExtAttr: org.nrg.attr.TextWithAttrsAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Attribute definition for external values with text and/or attribute-style values.
 *
 * <p><strong>Thread Safety:</strong> This class is <strong>NOT thread-safe</strong>.
 * Instances maintain mutable state during fold operations and must only be used
 * from a single thread. Do not share instances across threads or use with parallel streams.</p>
 */
public class TextWithAttrsAttrDef<S,V>
extends AbstractExtAttrDef<S,V,Map<S,V>> {
    private final S s;
    private final Map<String,S> attrs;
    private final boolean ignoreNull;
    private final Set<S> optional;
    // Mutable state - tracks invalid attributes during reduction (NOT THREAD-SAFE)
    private final Set<S> invalid = new HashSet<>();

    public TextWithAttrsAttrDef(final String name, final S s,
            final Map<String,? extends S> m,
            final boolean ignoreNull,
            final Iterable<S> optional) {
        super(name, Stream.concat(
                m.values().stream(),
                null == s ? Stream.empty() : Stream.of(s))
                .toList());
        this.s = s;
        this.attrs = Map.copyOf(m);
        this.ignoreNull = ignoreNull;
        this.optional = optional instanceof Collection<S> collection ?
                Set.copyOf(collection) :
                StreamSupport.stream(optional.spliterator(), false).collect(Collectors.toUnmodifiableSet());
    }

    public TextWithAttrsAttrDef(final String name, final S s,
            final String[] names, final S[] attrs,
            final boolean ignoreNull, final Iterable<S> optional) {
        this(name, s, Utils.zipmap(names, attrs), ignoreNull, optional);
    }

    public TextWithAttrsAttrDef(final String name, final S s,
            final String[] names, final S[] attrs,
            final boolean ignoreNull) {
        this(name, s, Utils.zipmap(names, attrs), ignoreNull, Collections.emptyList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final Map<S,V> a) throws NoUniqueValueException {
        final V v = invalid.contains(s) ? null : a.get(s);
        final Map<String,String> attrValues = new LinkedHashMap<>();
        for (final Map.Entry<String,S> me : attrs.entrySet()) {
            final S sa = me.getValue();
            if (null != sa && !invalid.contains(sa)) {
                final V va = a.get(sa);
                if (null != va) {
                    attrValues.put(me.getKey(), va.toString());
                } else if (!ignoreNull && optional.contains(sa)) {
                    invalid.add(sa);
                } else {
                    throw new NoUniqueValueException(this);
                }
            }
        }
        return Stream.of(new BasicExtAttrValue(getName(),
                null == v ? null : v.toString(), attrValues));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<S,V> accumulate(final Map<S,V> a, final Map<? extends S,? extends V> m)
            throws ExtAttrException {
        final Map<S,V> anew = a instanceof LinkedHashMap ? a : new LinkedHashMap<>(a);
        if (null != s) {
            foldone(anew, s, m.get(s));
        }
        for (final S sa : attrs.values()) {
            foldone(anew, sa, m.get(sa));
        }
        return anew;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<S, V> combine(Map<S, V> a1, Map<S, V> a2) throws ExtAttrException {
        return accumulate(a1, a2);
    }

    /**
     * Fold one native attribute in place
     * @param a accumulator
     * @param si native attribute index
     * @param vi native attribute value
     * @throws ConversionFailureException if the attribute has a null value and ignoreNull is false
     * @throws NoUniqueValueException if the attribute has multiple conflicting values
     */
    private void foldone(final Map<S,V> a, final S si, final V vi)
            throws ExtAttrException {
        if (null == vi) {
            if (ignoreNull) {
                // ok, continue
            } else if (optional.contains(si)) {
                invalid.add(si);
                return;
            } else {
                throw new ConversionFailureException(this, si, null, "attribute has null value: " + si);
            }
        }
        final V va = a.get(si);
        if (null != va && !va.equals(vi)) {
            if (optional.contains(si)) {
                invalid.add(si);
                return;
            } else {
                throw new NoUniqueValueException(this, new String[] { va.toString(), null == vi ? null : vi.toString() });
            }
        }
        a.put(si, vi);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<S,V> identity() { return new LinkedHashMap<>(); }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return super.toString() + "+" +
                attrs.entrySet().stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(","));
    }
}
