/*
 * ExtAttr: org.nrg.attr.Foldable
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

/**
 * Operations needed for a fold (reduce)
 * @param <T> value type
 * @param <A> accumulator type
 * @param <E> error type
 */
public interface Foldable<T, A, E extends Exception> {
    /**
     * Get the reduction value type empty value.
     *
     * @return empty value
     */
    A identity();

    /**
     * Extract a value from the provided map and fold it into the
     * accumulator.
     *
     * @param a fold accumulator
     * @param t individual data element
     *
     * @return updated accumulator
     */
    A accumulate(A a, T t) throws E;

    /**
     * Combine the two provided accumulator values
     * @param a1 accumulator
     * @param a2 accumulator
     *
     * @return combined accumulator
     */
    A combine(A a1, A a2) throws E;
}
