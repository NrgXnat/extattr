/*
 * ExtAttr: org.nrg.attr.NativeAttr
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Stub native attribute type used for unit tests
 */
@SuppressWarnings("unchecked")
public record NativeAttr(String name) implements Comparable<NativeAttr> {
    private static final Map<NativeAttr,Map<NativeAttr,Integer>> comparisons = new HashMap<>();

    @Override
    public final String toString() {
        return name;
    }

    @Override
    public int compareTo(final NativeAttr other) {
        return comparisons.get(this).get(other);
    }

    public static final NativeAttr A = new NativeAttr("NativeAttr A");
    public static final NativeAttr B = new NativeAttr("NativeAttr B");
    public static final NativeAttr C = new NativeAttr("NativeAttr C");
    public static final NativeAttr D = new NativeAttr("NativeAttr D");

    public interface RWAttrDefSet<S,V> extends AttrDefs<S> {
        RWAttrDefSet<S,V> addExtAttrDef(ExtAttrDef<S> ead);
    }

    public static final class SampleAttrDefSet<S,V> implements AttrDefs<S> {
        private final Set<S> nas = new HashSet<>();
        private final Map<String,ExtAttrDef<S>> defs = new LinkedHashMap<>();

        public SampleAttrDefSet(ExtAttrDef<S>...eads) {
            for (final ExtAttrDef<S> ead : eads)
                addExtAttrDef(ead);
        }

        public Set<S> getNativeAttrs() {
            return new HashSet<>(nas);
        }

        public ExtAttrDef<S> getExtAttrDef(final String name) {
            return defs.get(name);
        }

        @Override
        public Iterator<ExtAttrDef<S>> iterator() {
            return Collections.unmodifiableCollection(defs.values()).iterator();
        }

        @Override
        public Stream<ExtAttrDef<S>> stream() {
            return defs.values().stream();
        }

        public SampleAttrDefSet<S,V> addExtAttrDef(final ExtAttrDef<S> ead) {
            defs.put(ead.getName(), ead);
            nas.addAll(ead.getAttrs());
            return this;
        }
    }

    public static final ExtAttrDef<NativeAttr> fextA = new SingleValueTextAttr<>("ext-A", NativeAttr.A);
    public static final ExtAttrDef<NativeAttr> fextC_BA =
        new TextWithAttrsAttrDef<NativeAttr,String>("ext-C", NativeAttr.C,
                Map.of("B", NativeAttr.B, "A", NativeAttr.A), true,
                Collections.emptySet());

    public static final SampleAttrDefSet<NativeAttr,Float> frads = new SampleAttrDefSet<>(fextA, fextC_BA);

    public static final SampleAttrDefSet<NativeAttr,Float> emptyFrads = new SampleAttrDefSet<>();

    static {
        final Map<NativeAttr,Integer> compareA = new HashMap<>();
        compareA.put(A, 0);
        compareA.put(B, -1);
        compareA.put(C, -2);
        compareA.put(D, -3);
        comparisons.put(A, compareA);
        final Map<NativeAttr,Integer> compareB = new HashMap<>();
        compareB.put(A, 1);
        compareB.put(B, 0);
        compareB.put(C, -1);
        compareB.put(D, -2);
        comparisons.put(B, compareB);
        final Map<NativeAttr,Integer> compareC = new HashMap<>();
        compareC.put(A, 2);
        compareC.put(B, 1);
        compareC.put(C, 0);
        compareC.put(D, 1);
        comparisons.put(C, compareC);
        final Map<NativeAttr,Integer> compareD = new HashMap<>();
        compareD.put(A, 3);
        compareD.put(B, 2);
        compareD.put(C, 1);
        compareD.put(D, 0);
        comparisons.put(D, compareD);
    }
}
