/*
 * DicomBrowser: org.nrg.attr.ExtAttrException
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

/**
 * Represents an error in retrieving or translating an external attribute value
 * @author Kevin A. Archie <karchie@npg.wustl.edu>
 *
 */
public class ExtAttrException extends Exception {
  /**
   * @param message
   */
  public ExtAttrException(String message) {
    super(message);
  }

  /**
   * @param cause
   */
  public ExtAttrException(Throwable cause) {
    super(cause);
  }

  /**
   * @param message
   * @param cause
   */
  public ExtAttrException(String message, Throwable cause) {
    super(message, cause);
  }
}
