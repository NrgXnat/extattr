/*
 * ExtAttr: org.nrg.attr.IntegerExtAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.stream.Stream;

public class IntegerExtAttrDef<S> extends NumericExtAttrDef<Integer, S> {
    private static final int DEFAULT_SCALE = 1;
    private int scale = DEFAULT_SCALE;
    
    public IntegerExtAttrDef(final String name, final S attr) {
        super(name, attr);
    }
    
    /**
     * {@inheritDoc}}
     */
    @Override
    public Stream<ExtAttrValue> apply(final Integer a) throws ExtAttrException {
        return applyInteger(a);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer scale(final Integer d) { return scale * d; }

    /**
     * Set the scale factor for this attribute
     * @param s scale factor
     * @return this
     */
    public IntegerExtAttrDef<S> setScale(final int s) {
        this.scale = s;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer valueOf(final String s) { return Integer.valueOf(s); }
}
