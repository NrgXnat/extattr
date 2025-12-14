/*
 * ExtAttr: org.nrg.attr.ConstantAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * ExtAttrDef that always produces a fixed value.
 */
public class ConstantAttrDef<S>
extends AbstractExtAttrDef<S,Object,Object> {
    private final ExtAttrValue v;

    /**
     * Create an ExtAttrDef that always returns the provided value.
     * @param v return value
     */
    @SuppressWarnings("unchecked")
    public ConstantAttrDef(final ExtAttrValue v) {
        super(v.getName());
        this.v = v;
    }

    /**
     * Create an ExtAttrDef with the given name, returning the given
     * value.
     * @param name attribute name
     * @param value attribute value
     */
    public ConstantAttrDef(final String name, final String value) {
        this(new BasicExtAttrValue(name, value));
    }

    /**
     * {@inheritDoc}
     */
    public Object identity() { return null; }

    /**
     * {@inheritDoc}
     */
    public Object accumulate(final Object o, final Map<? extends S,?> m) {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object combine(Object a1, Object a2) { return null; }

    /**
     * {@inheritDoc}
     */
    public Stream<ExtAttrValue> apply(final Object object) {
        return Stream.of(v);
    }

    /**
     * {@inheritDoc}
     */
    public int hashCode() {
        return Objects.hash(getName(), v);
    }

    /**
     * {@inheritDoc}
     */
    public boolean equals(final Object o) {
        if (o instanceof ConstantAttrDef<?> oav) {
            return getName().equals(oav.getName()) && v.equals(oav.v);
        } else {
            return false;
        }
    }
}
