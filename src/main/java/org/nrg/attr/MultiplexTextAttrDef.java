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
                .map(e -> new BasicExtAttrValue(String.format(format, e.getKey()),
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
            throw new ConversionFailureException(this, v, "index attribute is missing");
        }
        final V av = a.get(index);
        if (null == av) {
            a.put(index, v);
        } else if (!av.equals(v)) {
            throw new ConversionFailureException(this, av,
                    "attribute has conflicting value " + v + " for index " + index);
        }
        return a;
    }

    /*
     * {@inheritDoc}
     */
    @Override
    public Map<V, V> combine(Map<V, V> a1, Map<V, V> a2) throws ExtAttrException {
        a1.putAll(a2);
        return a1;
    }

    /*
     * {@inheritDoc}
     */
    @Override
    public Map<V,V> identity() { return new LinkedHashMap<>(); }
}
