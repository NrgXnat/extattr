/*
 * ExtAttr: org.nrg.attr.AttrAdapter
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.List;
import java.util.Map;

/**
 * Adapter between external attributes and the underlying native attributes
 * with index type S and value type V.
 */
public interface AttrAdapter<S,V> {
    /**
     * Adds sets of attributes to the adapter
     * @param attrs AttributeSets for conversion
     */
    void add(AttrDefs<S>...attrs);

    /**
     * Adds attributes to the adapter
     * @param attrs external attributes for conversion
     */
    void add(ExtAttrDef<S>...attrs);

    /**
     * Adds attributes to the adapter
     * @param attrs external attributes for conversion
     */
    void add(Iterable<? extends ExtAttrDef<S>> attrs);

    /**
     * Removes the named attributes
     * @param attrNames names of attributes to remove
     * @return number of external attributes removed
     */
    int remove(String...attrNames);

    /**
     * Removes the attributes based on the provided underlying native attributes.
     * @param nativeAttrs native attributes
     * @return number of external attributes removed
     */
    int remove(S...nativeAttrs);

    /**
     * Get the single value for each external attribute that has been defined
     * for this adapter
     * @param failed Map of external attribute definition to failure details
     *               through which information about failures is returned
     * @return List of external attribute values, in the order they were added
     */
    List<ExtAttrValue> getValues(Map<ExtAttrDef<S>, Throwable> failed);

    /**
     * Given a map of underlying attribute values, return the calculated ExtAttrValues
     * @param given provided native attribute values
     * @param failed Map of external attribute definition to failure details
     *               through which information about failures is returned
     * @return calculated values
     */
    List<ExtAttrValue> getValuesGiven(Map<S,V> given, Map<ExtAttrDef<S>, Throwable> failed);
}
