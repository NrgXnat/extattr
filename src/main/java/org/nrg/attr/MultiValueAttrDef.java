/*
 * ExtAttr: org.nrg.attr.MultiValueAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;


public class MultiValueAttrDef<S,V,A> extends AbstractExtAttrDef<S,V,Set<A>> {
    private final EvaluableAttrDef<S,V,A> attr;
    
    public MultiValueAttrDef(final EvaluableAttrDef<S,V,A> attr) {
        super(attr.getName(), attr.getAttrs());
        this.attr = attr;
    }
    
    public static <S,V,A> MultiValueAttrDef<S,V,A> wrap(final EvaluableAttrDef<S,V,A> attr) {
        return new MultiValueAttrDef<>(attr);
    }
    
    public Set<A> identity() { return new LinkedHashSet<>(); }
    
    public Set<A> accumulate(final Set<A> a, final Map<? extends S, ? extends V> m) {
        final Set<A> anew = a instanceof LinkedHashSet ? a : new LinkedHashSet<>(a);
        try {
            anew.add(attr.accumulate(attr.identity(), m));
        } catch (ExtAttrException e) {
            System.out.println("error " + e.getMessage());
            e.printStackTrace();
        }
        return anew;
    }

    @Override
    public Set<A> combine(Set<A> a1, Set<A> a2) throws ExtAttrException {
        final Set<A> anew = a1 instanceof LinkedHashSet ? a1 : new LinkedHashSet<>(a1);
        anew.addAll(a2);
        return anew;
    }

    public Stream<ExtAttrValue> apply(final Set<A> as) throws ExtAttrException {
        try {
            return as.stream().flatMap(a -> {
                try {
                    return attr.apply(a);
                } catch (ExtAttrException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (RuntimeException err) {
            if (err.getCause() instanceof ExtAttrException e) {
                throw e;
            } else {
                throw err;
            }
        }
    }
}
