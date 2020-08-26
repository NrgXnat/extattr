/*
 * DicomBrowser: org.nrg.attr.ExtAttrValue
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.util.Map;
import java.util.Set;

/**
 * @author Kevin A. Archie <karchie@npg.wustl.edu>
 *
 */
public interface ExtAttrValue {
  Map<String,String> getAttrs();
  @Deprecated
  Set<String> getAttrNames();
  @Deprecated
  String getAttrValue(String name);
  String getName();
  String getText();
}
