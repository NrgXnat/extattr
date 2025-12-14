/*
 * ExtAttr: org.nrg.attr.NumericExtAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;


public abstract class NumericExtAttrDef<N extends Number,S> extends AbstractExtAttrDef<S,Object,N> {
    private final S attr;

     @SuppressWarnings("unchecked")
    public NumericExtAttrDef(final String name, final S attr) {
        super(name, attr);
        this.attr = attr;
    }

    /**
     * Scale the provided number by the attribute's scaling factor
     * @param n number
     * @return scaled number
     */
    public abstract N scale(N n);

    /**
     * Get the numeric value of the given string
     * @param s string that can be parsed to the attribute's numeric type
     * @return numeric value
     */
    public abstract N valueOf(String s);

    /**
     * {@inheritDoc}
     */
    @Override
    public N accumulate(final N a, final Map<? extends S,?> m)
    throws ExtAttrException {
        final Object ov = m.get(attr);
        if (null == ov) {
            return a;
        }
        final N n;
        try {
            n = valueOf(ov.toString());
        } catch (NumberFormatException e) {
            throw new ConversionFailureException(this, ov, "unable to convert", e);
        }
        if (null == a || a.equals(n)) {
            return n;
        } else {
            throw new NoUniqueValueException(this.getName(), Arrays.asList(a, n));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public N combine(final N a1, final N a2) throws ExtAttrException {
        if (Objects.equals(a1, a2) || a2 == null) {
            return a1;
        } else if (null == a1) {
            return a2;
        } else {
            throw new NoUniqueValueException(this.getName(), Arrays.asList(a1, a2));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public N identity() { return null; }
}
