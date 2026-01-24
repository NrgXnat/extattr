/*
 * ExtAttr: org.nrg.attr.MultiplexTextAttrDef
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;


public class MultiplexTextAttrDef<S,V> extends AbstractExtAttrDef<S,V,Map<V,V>> {
    private final String format;
    private final S attr, indexattr;
    
    @SuppressWarnings("unchecked")
    public MultiplexTextAttrDef(final String name, final String multiNameFormat,
            final S attr, final S indexAttr) {
        super(name, attr, indexAttr);
        this.format = multiNameFormat;
        this.attr = attr;
        this.indexattr = indexAttr;
    }

    /*
     * {@inheritDoc}
     */
    @Override
    public Stream<ExtAttrValue> apply(Map<V,V> vs) throws ConversionFailureException {
        return vs.entrySet().stream()
                .map(e -> new BasicExtAttrValue(format.formatted(e.getKey()),
                        Objects.toString(e.getValue(), null)))
                .map(ExtAttrValue.class::cast);
    }

    /*
     * {@inheritDoc}
     */
    @Override
    public Map<V,V> accumulate(final Map<V,V> a, final Map<? extends S,? extends V> m)
    throws ConversionFailureException {
        final V index = m.get(indexattr);
        final V v = m.get(attr);
        if (null == index) {
            throw new ConversionFailureException(this, attr, v, "index attribute is missing");
        }
        final V av = a.get(index);
        if (null == av) {
            final Map<V,V> anew = a instanceof LinkedHashMap ? a : new LinkedHashMap<>(a);
            anew.put(index, v);
            return anew;
        } else if (!av.equals(v)) {
            throw new ConversionFailureException(this, attr, av,
                    "attribute has conflicting value " + v + " for index " + index);
        }
        return a;
    }

    /*
     * {@inheritDoc}
     */
    @Override
    public Map<V, V> combine(Map<V, V> a1, Map<V, V> a2) throws ExtAttrException {
        final Map<V, V> anew = a1 instanceof LinkedHashMap ? a1 : new LinkedHashMap<>(a1);
        anew.putAll(a2);
        return anew;
    }

    /*
     * {@inheritDoc}
     */
    @Override
    public Map<V,V> identity() { return new LinkedHashMap<>(); }
}
