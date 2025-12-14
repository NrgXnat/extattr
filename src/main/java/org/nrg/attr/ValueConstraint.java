/*
 * ExtAttr: org.nrg.attr.ValueConstraint
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Map;
import java.util.Objects;


public class ValueConstraint<S,V> implements Map.Entry<S,V>{
    private final S s;
    private final V v;

    public ValueConstraint(final S attribute, final V value) {
        this.s = attribute;
        this.v = value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public S getKey() { return s; }

    /**
     * {@inheritDoc}
     */
    @Override
    public V getValue() { return v; }

    /**
     * {@inheritDoc}
     */
    @Override
    public V setValue(V v) { throw new UnsupportedOperationException(); }

    /**
     * {@inheritDoc}
     */
    @Override
    public final boolean equals(final Object o) {
        if (o instanceof ValueConstraint<?,?> vc) {
            return Objects.equals(s, vc.s) && Objects.equals(v, vc.v);
        } else {
            return false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final int hashCode() {
        return Objects.hash(s, v);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final String toString() {
        return s + "->" + v;
    }
}
