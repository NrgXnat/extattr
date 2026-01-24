/*
 * ExtAttr: org.nrg.attr.NoUniqueValueException
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.io.Serial;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

/**
 * Indicates that an attribute that was expected to have a unique value
 * over some subset of a native file set is either undefined or has
 * multiple values.
 */
public class NoUniqueValueException extends ExtAttrException {
    @Serial
    private static final long serialVersionUID = -1215056367620763036L;
    private final String[] values;

    private static String[] attrValuesToStrings(final ExtAttrValue[] vals) {
        final String[] values = new String[vals.length];
        for (int i = 0; i < vals.length; i++) {
            final StringBuilder sb = new StringBuilder();
            sb.append(vals[i].getText());
            for (final Map.Entry<String,String> me : vals[i].getAttrs().entrySet()) {
                sb.append(" ").append(me.getKey()).append("=").append(me.getValue());
            }
            values[i] = sb.toString();
        }
        return values;
    }

    public NoUniqueValueException(final ExtAttrDef<?> attr) {
        super(attr, "Attribute " + attr.getName() + " has no value defined");
        this.values = new String[0];
    }

    public NoUniqueValueException(final ExtAttrDef<?> attr, String[] vals) {
        super(attr, "Attribute " + attr.getName() + " does not have a unique value (" + Arrays.asList(vals) + ")");
        this.values = vals;
    }

    public NoUniqueValueException(final ExtAttrDef<?> attr, Collection<?> vals) {
        super(attr, "Attribute " + attr.getName() + " does not have a unique value (" + vals + ")");
        this.values = new String[vals.size()];
        final Iterator<?> vi = vals.iterator();
        for (int i = 0; vi.hasNext(); i++) {
            this.values[i] = vi.next().toString();
        }
    }

    public NoUniqueValueException(final ExtAttrDef<?> attr, final ExtAttrValue[] vals) {
        this(attr,attrValuesToStrings(vals));
    }

    public String[] getValues() { return values; }
}
