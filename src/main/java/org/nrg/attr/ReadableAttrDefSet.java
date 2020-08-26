/*
 * DicomBrowser: org.nrg.attr.ReadableAttrDefSet
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Collection;

/**
 * Read-only interface to an AttrDefSet
 * @author Kevin A. Archie <karchie@npg.wustl.edu>
 * @version $Revision: 1.1 $
 */
public interface ReadableAttrDefSet<S,V> extends Iterable<ExtAttrDef<S,V>> {
  public ExtAttrDef<S,V> getExtAttrDef(String name);
  public Collection<S> getNativeAttrs();
}
