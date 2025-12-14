/*
 * ExtAttr: org.nrg.attr.AbstractAttrAdapter
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import java.util.stream.Stream;

/**
 * Organizes conversion from native attributes (those found in
 * a data file format, such as DICOM or ECAT), with attribute index
 * type S and value type V, to external attributes with type
 * ExtAttrValue.
 */
public abstract class AbstractAttrAdapter<S, V> implements AttrAdapter<S, V> {
    private final MutableAttrDefs<S> _attrDefs;

    public AbstractAttrAdapter(final MutableAttrDefs<S> attrDefs,
                               final AttrDefs<S>... attrs) {
        _attrDefs = attrDefs;
        add(attrs);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void add(final AttrDefs<S>... attrs) {
        _attrDefs.add(attrs);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void add(final ExtAttrDef<S>... attrs) {
        add(Arrays.asList(attrs));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void add(final Iterable<? extends ExtAttrDef<S>> attrs) {
        for (final ExtAttrDef<S> a : attrs) {
            _attrDefs.add(a);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final List<ExtAttrValue> getValues() throws ExtAttrException {
        return getValuesGiven(Collections.emptyMap());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final List<ExtAttrValue> getValuesGiven(
            final Map<S, V> given
    ) throws ExtAttrException {
        try {
            return _attrDefs.stream()
                    .flatMap(ea -> {
                        try {
                            return ((EvaluableAttrDef<S, V, ?>) ea).reduce(getUniqueCombinationsGivenValues(given, ea.getAttrs()));
                        } catch (ExtAttrException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();
        } catch (RuntimeException err) {
            if (err.getCause() instanceof ExtAttrException e) {
                throw e;
            } else {
                throw err;
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final int remove(final S... nativeAttrs) {
        int removed = 0;
        for (final S attr : nativeAttrs) {
            removed += _attrDefs.remove(attr);
        }
        return removed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final int remove(final String... attrNames) {
        int removed = 0;
        for (final String name : attrNames) {
            removed += _attrDefs.remove(name);
        }
        return removed;
    }

    /**
     * Get all combinations of values of the listed native attributes that may be used
     * to derive values for this external attributes, given a map of underlying native attribute values.
     * @param given native attribute values
     * @param attrs indices of native attributes to consider
     * @return value combinations of the requested attributes
     */
    protected abstract Stream<Map<S, V>>
    getUniqueCombinationsGivenValues(Map<S, V> given, Collection<S> attrs);

    /**
     * Get the external attributes derived using this adapter.
     * @return external attributes
     */
    protected final MutableAttrDefs<S> getDefs() {
        return _attrDefs;
    }
}
