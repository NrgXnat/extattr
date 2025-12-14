/*
 * ExtAttr: org.nrg.attr.EvaluableAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Map;
import java.util.stream.Stream;

/**
 * An external attribute value definition that can be evaluated over native attributes
 * @param <S> native attribute type
 * @param <V> native attribute value type
 * @param <A> accumulator type
 */
public interface EvaluableAttrDef<S,V,A>
extends ExtAttrDef<S>, Foldable<Map<? extends S,? extends V>,A, ExtAttrException> {
    /**
     * Derive a stream of external attribute values from the provided accumulator.
     * @param a accumulator
     * @return values
     */
    Stream<ExtAttrValue> apply(A a) throws ExtAttrException;

    /**
     * {@inheritDoc}
     */
    @Override
    A accumulate(A a, Map<? extends S,? extends V> m) throws ExtAttrException;

    /**
     * Fold the provided native attribute value maps into a stream of external attribute values.
     * @param ms native attribute value maps
     * @return external attribute values
     */
    Stream<ExtAttrValue> reduce(Stream<? extends Map<? extends S,? extends V>> ms) throws ExtAttrException;
}
