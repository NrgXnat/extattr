/*
 * DicomBrowser: org.nrg.attr.AttrDefSet
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.*;

/**
 * Describes a group of external attributes and their conversions from native fields
 *
 * @author Kevin A. Archie <karchie@wustl.edu>
 */
public class AttrDefSet<S, V> implements ReadableAttrDefSet<S, V> {
    public AttrDefSet(final Comparator<S> comparator) {
        _nativeAttrs = new TreeSet<S>(comparator);
    }

    public AttrDefSet() {
        this(null);
    }

    public AttrDefSet(final Comparator<S> comparator, final ReadableAttrDefSet<S, V> base, final ExtAttrDef<S, V>... adds) {
        this(comparator);
        add(base);
        addAll(Arrays.asList(adds));
    }

    public AttrDefSet(final ReadableAttrDefSet<S, V> base, final ExtAttrDef<S, V>... adds) {
        this(null, base, adds);
    }

    private static final String LINE_SEPARATOR = System.getProperty("line.separator");

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    public String toString() {
        final StringBuilder sb = new StringBuilder(super.toString());
        sb.append(LINE_SEPARATOR);
        for (final ExtAttrDef<S, V> ead : _extAttrs.values()) {
            sb.append("  ").append(ead).append(LINE_SEPARATOR);
        }
        return sb.toString();
    }

    /**
     * Adds a new external attribute to this set.
     *
     * @param extAttrDef external attribute specification
     */
    public ExtAttrDef<S, V> add(final ExtAttrDef<S, V> extAttrDef) {
        final String name = extAttrDef.getName();
        if (_extAttrs.containsKey(name)) {
            throw new IllegalArgumentException("Redefined external attribute " + name);
        }
        synchronized (this) {
            _extAttrs.put(name, extAttrDef);
            _nativeAttrs.addAll(extAttrDef.getAttrs());
        }
        return extAttrDef;
    }

    /**
     * Adds multiple external attributes to this set.
     *
     * @param extAttrDefs A collection of external attribute specifications
     */
    public AttrDefSet<S, V> addAll(final Collection<? extends ExtAttrDef<S, V>> extAttrDefs) {
        for (final ExtAttrDef<S, V> a : extAttrDefs) {
            add(a);
        }
        return this;
    }

    /**
     * Defines a new placeholder external attribute:
     * no value is assigned from the native information
     *
     * @param name name of the external attribute
     */
    public ExtAttrDef<S, V> add(String name) {
        return add(new ExtAttrDef.Empty<S, V>(name));
    }

    /**
     * Defines a new external attribute with a fixed value
     *
     * @param name  The name of the external attribute to be added.
     * @param value The value of the external attribute to be added.
     */
    public ExtAttrDef<S, V> add(final String name, final String value) {
        return add(new ExtAttrDef.Constant<S, V>(name, value));
    }

    /**
     * Defines a new external attribute, using the default (null) converter
     *
     * @param name name of the external attribute
     * @param attr identifier of the native attribute
     */
    public ExtAttrDef<S, V> add(String name, S attr) {
        return add(new ExtAttrDef.Text<S, V>(name, attr));
    }

    /**
     * Copies all the attributes from another set to this one.
     * There should be no overlapping attribute definitions.
     *
     * @param others Other AttrDefSet from which attributes are to be copied.
     */
    @SafeVarargs
    public final AttrDefSet<S, V> add(final ReadableAttrDefSet<S, V>... others) {
        for (final ReadableAttrDefSet<S, V> other : others) {
            for (final ExtAttrDef<S, V> extAttrDef : other) {
                assert !_extAttrs.containsKey(extAttrDef.getName());
                add(extAttrDef);
            }

            // All of the native attributes from the old set should
            // have been implicitly transferred.
            boolean assertionsActive = false;
            assert assertionsActive = true;
            if (assertionsActive) {
                for (final S attr : other.getNativeAttrs()) {
                    assert _nativeAttrs.contains(attr);
                }
            }
        }
        return this;
    }

    /**
     * Removes the named attribute from this set.
     *
     * @param name The name of the external attribute
     *
     * @return The number of attributes removed (1 if present, 0 otherwise)
     */
    public int remove(final String name) {
        return (null == _extAttrs.remove(name)) ? 0 : 1;
    }


    /**
     * Removes any external attributes using the indicated native attribute from this set.
     *
     * @param attr native attribute to be removed
     *
     * @return The number of external attributes removed
     */
    public int remove(final S attr) {
        int count = 0;

        synchronized (this) {
            for (Iterator<Map.Entry<String, ExtAttrDef<S, V>>> i = _extAttrs.entrySet().iterator(); i.hasNext(); ) {
                final Map.Entry<String, ExtAttrDef<S, V>> e = i.next();
                if (e.getValue().getAttrs().contains(attr)) {
                    i.remove();
                    count++;
                }
            }

            // Rebuild the native attributes set
            _nativeAttrs.clear();
            for (ExtAttrDef<S, V> ea : this) {
                _nativeAttrs.addAll(ea.getAttrs());
            }
        }

        return count;
    }

    /**
     * Specifies an iteration over the attribute definitions in the
     * same order they were defined.
     */
    public Iterator<ExtAttrDef<S, V>> iterator() {
        return Collections.unmodifiableCollection(_extAttrs.values()).iterator();
    }


    /**
     * @param name name of an external attribute defined in this set
     *
     * @return attribute definition object
     */
    public ExtAttrDef<S, V> getExtAttrDef(final String name) {
        return _extAttrs.get(name);
    }


    /**
     * Gets the tag values for all native attributes used in this set.
     *
     * @return Set of native tag values
     */
    public Set<S> getNativeAttrs() {
        return Collections.unmodifiableSet(_nativeAttrs);
    }

    final private Map<String, ExtAttrDef<S, V>> _extAttrs = new LinkedHashMap<>();
    final private Set<S>                        _nativeAttrs;
}
