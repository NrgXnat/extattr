/*
 * ExtAttr: org.nrg.attr.RealExtAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.stream.Stream;


public class RealExtAttrDef<S> extends NumericExtAttrDef<Double,S> {
    private static final double DEFAULT_SCALE = 1.0;
    private double scale = DEFAULT_SCALE;

    public RealExtAttrDef(final String name, final S attr) {
        super(name, attr);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final Stream<ExtAttrValue> apply(final Double a) throws ExtAttrException {
        return applyDouble(a);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double scale(final Double d) { return scale * d; }

    public RealExtAttrDef<S> setScale(final double s) {
        this.scale = s;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double valueOf(final String s) { return Double.valueOf(s); }
}
