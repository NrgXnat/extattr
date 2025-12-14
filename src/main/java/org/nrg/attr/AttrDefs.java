/*
 * ExtAttr: org.nrg.attr.AttrDefs
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Set;
import java.util.stream.Stream;

/**
 * Bundle of external attribute definitions with native attribute index type S
 */
public interface AttrDefs<S> extends Iterable<ExtAttrDef<S>> {
    /**
     * Retrieve the underlying native attribute indices.
     * @return native attributes
     */
    Set<S> getNativeAttrs();

    /**
     * Retrieve attributes definitions in the order of definition
     * @return attribute definitions
     */
    Stream<ExtAttrDef<S>> stream();
}
