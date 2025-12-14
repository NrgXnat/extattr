/*
 * ExtAttr: org.nrg.CausedIOException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg;

import java.io.IOException;
import java.io.Serial;

/**
 * IOException with a cause.
 */
public class CausedIOException extends IOException {
    @Serial
    private static final long serialVersionUID = -7062881356665029210L;

    public CausedIOException(final String message, final Throwable cause) {
        super(message);
        initCause(cause);
    }

    public CausedIOException(final Throwable cause) {
        super(cause == null ? null : cause.toString());
        initCause(cause);
    }
}
