/*
 * ExtAttr: org.nrg.attr.AbstractExtAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;


public abstract class AbstractExtAttrDef<S,V,A>
implements ExtAttrDef<S>,EvaluableAttrDef<S,V,A> {
    final private Set<S> attrs;
    final private Set<S> optional = new LinkedHashSet<>();
    final private String name;

    protected AbstractExtAttrDef(final String name, final Iterable<S> attrs) {
        this.attrs = attrs instanceof Collection<S> collection ?
                Set.copyOf(collection) :
                StreamSupport.stream(attrs.spliterator(), false).collect(Collectors.toUnmodifiableSet());
        this.name = name;
    }

    protected AbstractExtAttrDef(final String name, final S...attrs) {
        this(name, Arrays.asList(attrs));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<S> getAttrs() {
        return attrs;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Basic apply implementation for subclasses with A=String
     * @param value content
     * @return ExtAttrValue representing the content
     * @throws NoUniqueValueException if the value is null or empty
     */
    protected Stream<ExtAttrValue> applyString(final String value) throws ExtAttrException {
        if (null == value || value.isEmpty()) {
            throw new NoUniqueValueException(getName());
        } else {
            return Stream.of(new BasicExtAttrValue(name, value));
        }
    }

    /**
     * Basic apply implementation for subclasses with A=Double
     * @param a content
     * @return ExtAttrValue representing the content
     * @throws NoUniqueValueException if the value is null
     */
    protected Stream<ExtAttrValue> applyDouble(final Double a) throws ExtAttrException {
        if (null == a) {
            throw new NoUniqueValueException(this.getName());
        } else {
            return Stream.of(new BasicExtAttrValue(getName(), String.valueOf(a)));
        }
    }

    /**
     * Basic apply implementation for subclasses with A=Integer
     * @param a content
     * @return ExtAttrValue representing the content
     * @throws NoUniqueValueException if the value is null
     */
    protected Stream<ExtAttrValue> applyInteger(final Integer a) throws ExtAttrException {
        if (null == a) {
            throw new NoUniqueValueException(this.getName());
        } else {
            return Stream.of(new BasicExtAttrValue(getName(), String.valueOf(a)));
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public final Stream<ExtAttrValue> reduce(final Stream<? extends Map<? extends S,? extends V>> ms)
            throws ExtAttrException {
        try {
            return apply(ms.reduce(identity(),
                    (a, m) -> {
                        try {
                            return accumulate(a, m);
                        } catch (ExtAttrException e) {
                            throw new RuntimeException(e);
                        }
                    },
                    (A a1, A a2) -> {
                        try {
                            return combine(a1, a2);
                        } catch (ExtAttrException e) {
                            throw new RuntimeException(e);
                        }
                    }));
        } catch (RuntimeException err) {
            if (err.getCause() instanceof ExtAttrException e) {
                throw e;
            } else {
                throw err;
            }
        }
    }

    /**
     * Derive values from the given attribute definition and stream of native attribute values.
     * @param ea external attribute
     * @param ms native attribute values
     * @return external attribute values
     * @param <S> native attribute index type
     * @param <V> native attribute value type
     */
    public static <S,V> Stream<ExtAttrValue> reduce(final ExtAttrDef<S> ea, final Stream<? extends Map<? extends S,? extends V>> ms)
            throws ExtAttrException {
        final AbstractExtAttrDef<S,V,?> attr = (AbstractExtAttrDef<S,V,?>)ea;
        return attr.reduce(ms);
    }

    /**
     * Make the given native attributes optional in deriving this external attribute.
     * @param attrs native attribute indices
     */
    public void makeOptional(final S...attrs) {
        optional.addAll(Arrays.asList(attrs));
    }

    /**
     * Make the given native attributes required in deriving this external attribute.
     * @param attrs native attribute indices
     */
    public void makeRequired(final S...attrs) {
        Arrays.asList(attrs).forEach(optional::remove);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean requires(S attr) {
        return attrs.contains(attr) && !optional.contains(attr);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return super.toString() + ":" + getName() + "(" +
                getAttrs().stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(",")) +
                ")";
    }

    /**
     * Common combine case: any non-null conflicts throw a NoUniqueValueException
     * @param a1 accumulator 1
     * @param a2 accumulator 2
     * @return the single value if a1 and a2 agree or either is null, null if both are null
     * @throws NoUniqueValueException if a1 and a2 are both non-null but different
     */
    protected A combineUnique(A a1, A a2) throws NoUniqueValueException {
        if (a1 == null || a1.equals(a2)) {
            return a2;
        } else if (a2 == null) {
            return a1;
        } else {
            throw new NoUniqueValueException(getName(), List.of(a1, a2));
        }
    }
}
