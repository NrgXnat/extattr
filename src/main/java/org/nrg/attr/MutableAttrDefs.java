/*
 * ExtAttr: org.nrg.attr.MutableAttrDefs
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Describes a group of external attributes and their conversions from native fields
 */
public class MutableAttrDefs<S> implements AttrDefs<S> {
    final private Map<String, Collection<ExtAttrDef<S>>> extAttrs = new LinkedHashMap<>();
    final private SortedSet<S> nativeAttrs;

    private static final String LINE_SEPARATOR = System.lineSeparator();

    public MutableAttrDefs() {
        this(null);
    }

    @SafeVarargs
    public MutableAttrDefs(final AttrDefs<S> base, final ExtAttrDef<S>... adds) {
        this(null, base, adds);
    }

    public MutableAttrDefs(final Comparator<S> comparator) {
        nativeAttrs = new TreeSet<>(comparator);
    }

    @SuppressWarnings("unchecked")
    public MutableAttrDefs(final Comparator<S> comparator,
                           final AttrDefs<S> base, final ExtAttrDef<S>... adds) {
        this(comparator);
        this.add(base);
        this.addAll(Arrays.asList(adds));
    }

    /**
     * Copies all the attributes from another set to this one.
     * There should be no overlapping attribute definitions.
     *
     * @param others AttrDefSet from which attributes are to be copied.
     *
     * @return This collection of mutable attribute definitions.
     */
    @SafeVarargs
    public final MutableAttrDefs<S> add(AttrDefs<S>... others) {
        for (final AttrDefs<S> other : others) {
            other.forEach(this::add);

            // All of the native attributes from the old set should
            // have been implicitly transferred.
            for (final S attr : other.getNativeAttrs()) {
                assert nativeAttrs.contains(attr);
            }
        }
        return this;
    }

    /**
     * Adds a new external attribute to this set.
     *
     * @param a external attribute specification
     *
     * @return The newly added external attribute.
     */
    public ExtAttrDef<S> add(ExtAttrDef<S> a) {
        synchronized (this) {
            extAttrs.computeIfAbsent(a.getName(), k -> new ArrayList<>()).add(a);
            nativeAttrs.addAll(a.getAttrs());
        }
        return a;
    }

    /**
     * Defines a new placeholder external attribute:
     * no value is assigned from the native information
     *
     * @param name name of the external attribute
     *
     * @return The newly added external attribute.
     */
    public ExtAttrDef<S> add(String name) {
        return add(new ConstantAttrDef<S>(name, null));
    }

    /**
     * Defines a new external attribute, using the default (null) converter
     *
     * @param name name of the external attribute
     * @param attr identifier of the native attribute
     *
     * @return The newly added external attribute.
     */
    public ExtAttrDef<S> add(String name, S attr) {
        return add(new SingleValueTextAttr<>(name, attr));
    }

    /**
     * Defines a new external attribute with a fixed value
     *
     * @param name  The name of the new external attribute.
     * @param value The value of the new external attribute.
     *
     * @return The newly added external attribute.
     */
    public ExtAttrDef<S> add(final String name, final String value) {
        return add(new ConstantAttrDef<S>(name, value));
    }

    /**
     * Adds multiple external attributes to this set.
     *
     * @param extAttrDefs Collection of external attribute specifications
     *
     * @return This collection of mutable attribute definitions.
     */
    public MutableAttrDefs<S> addAll(Collection<? extends ExtAttrDef<S>> extAttrDefs) {
        extAttrDefs.forEach(this::add);
        return this;
    }

    /**
     * Gets the tag values for all native attributes used in this set.
     *
     * @return Set of native tag values
     */
    public Set<S> getNativeAttrs() {
        return Collections.unmodifiableSet(nativeAttrs);
    }

    /**
     * Specifies an iteration over the attribute definitions in the
     * same order they were defined.
     * @return attribute definitions
     */
    @Override
    public Iterator<ExtAttrDef<S>> iterator() {
        return extAttrs.values().stream()
                .flatMap(Collection::stream)
                .iterator();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrDef<S>> stream() {
        return extAttrs.values().stream()
                .flatMap(Collection::stream);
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
            for (final Iterator<Map.Entry<String, Collection<ExtAttrDef<S>>>> mapIter = extAttrs.entrySet().iterator(); mapIter.hasNext(); ) {
                final Map.Entry<String, Collection<ExtAttrDef<S>>> entry = mapIter.next();
                final Iterator<ExtAttrDef<S>> collectionIter = entry.getValue().iterator();
                while (collectionIter.hasNext()) {
                    if (collectionIter.next().getAttrs().contains(attr)) {
                        collectionIter.remove();
                        count++;
                    }
                }
                if (entry.getValue().isEmpty()) {
                    mapIter.remove();
                }
            }

            // Rebuild the native attributes set
            nativeAttrs.clear();
            this.stream().map(ExtAttrDef::getAttrs).forEach(nativeAttrs::addAll);
        }

        return count;
    }

    /**
     * Removes the named attribute from this set.
     *
     * @param name The name of the external attribute
     *
     * @return The number of attributes removed (1 if present, 0 otherwise)
     */
    public int remove(String name) {
        final Collection<ExtAttrDef<S>> removed = extAttrs.remove(name);
        return (null == removed || removed.isEmpty()) ? 0 : 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder(super.toString());
        sb.append(LINE_SEPARATOR);
        extAttrs.values().stream().flatMap(Collection::stream)
                .forEach(ead -> sb.append("  ").append(ead).append(LINE_SEPARATOR));
        return sb.toString();
    }
}
