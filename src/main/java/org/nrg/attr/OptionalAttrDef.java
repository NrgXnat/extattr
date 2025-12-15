/*
 * ExtAttr: org.nrg.attr.OptionalAttrDef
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
 * OptionalAttrDef is a wrapper for another external attribute definition
 * that prevents any Exceptions from being thrown by reduce or apply; if
 * any exceptions are thrown from the underlying method, no exception is
 * thrown, but the eventual apply will return empty.
 *
 * <p><strong>Thread Safety:</strong> This class is <strong>NOT thread-safe</strong>.
 * Instances maintain mutable state to track validity during fold operations and must
 * only be used from a single thread. Do not share instances across threads or use
 * with parallel streams.</p>
 */
public class OptionalAttrDef<S,V,A> extends AbstractExtAttrDef<S,V,A> {
    public static <S,V,A> OptionalAttrDef<S,V,A> wrap(final EvaluableAttrDef<S,V,A> base) {
        return new OptionalAttrDef<S,V,A>(base);
    }

    private final EvaluableAttrDef<S,V,A> base;

    // Mutable state - tracks validity during reduction (NOT THREAD-SAFE)
    private boolean isValid = true;
    
    /**
     * @param base attribute definition to wrap
     */
    public OptionalAttrDef(final EvaluableAttrDef<S,V,A> base) {
        super(base.getName(), base.getAttrs());
        this.base = base;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(final A a) {
        if (isValid) {
            try {
                return base.apply(a);
            } catch (Throwable skip) {}
        }
        return Stream.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public A accumulate(final A a, final Map<? extends S,? extends V> m) {
        if (isValid) {
            try {
                return base.accumulate(a, m);
            } catch (Throwable t) {
                isValid = false;
                return a;
            }
        } else {
            return a;
        }
    }

    @Override
    public A combine(A a1, A a2) throws ExtAttrException {
        if (isValid) {
            try {
                return base.combine(a1, a2);
            } catch (Throwable t) {
                isValid = false;
                return a1;
            }
        } else {
            return a1;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public A identity() {
        return base.identity();
    }
}
