/*
 * ExtAttr: org.nrg.attr.ExtAttrException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.io.Serial;

/**
 * Represents an error in retrieving or translating an external attribute value
 */
public class ExtAttrException extends Exception {
    @Serial
    private final static long serialVersionUID = -2647676049257868400L;
    private final ExtAttrDef<?> def;

    /**
     * @param message    The message to set for the exception.
     */
    public ExtAttrException(ExtAttrDef<?> def, String message) {
        super(message);
        this.def = def;
    }

    /**
     * @param cause    The root exception for the error.
     */
    public ExtAttrException(ExtAttrDef<?> def, Throwable cause) {
        super(cause);
        this.def = def;
    }

    /**
     * @param message    The message to set for the exception.
     * @param cause      The root exception for the error.
     */
    public ExtAttrException(ExtAttrDef<?> def, String message, Throwable cause) {
        super(message, cause);
        this.def = def;
    }

    /**
     * The external attribute definition that could not be evaluated
     * @return attribute definition
     */
    public ExtAttrDef<?> getAttrDef() { return def; }
}
