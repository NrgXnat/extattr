/*
 * ExtAttr: org.nrg.attr.BasicExtAttrValue
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */
package org.nrg.attr;

import java.lang.IllegalArgumentException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;


/**
 * Represents the value of an external attribute element.
 * A ExtAttrValue may have a text value (corresponding to XML element text),
 * attribute values (element attributes), or both.
 */
public final class BasicExtAttrValue implements ExtAttrValue {
    private final String name;
    private final String textValue;
    private final Map<String, String> attrValues = new LinkedHashMap<>();

    @Override
    public boolean equals(final Object o) {
        if (o instanceof BasicExtAttrValue ov) {
            return Objects.equals(textValue, ov.textValue) && attrValues.equals(ov.attrValues);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, textValue, attrValues);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("<");
        sb.append(name);
        for (final Map.Entry<String, String> me : attrValues.entrySet()) {
            sb.append(" ");
            sb.append(me.getKey());
            sb.append("=\"");
            sb.append(me.getValue());
            sb.append("\"");
        }
        if (null == textValue) {
            sb.append("/>");
        } else {
            sb.append(">");
            sb.append(textValue);
            sb.append("</");
            sb.append(name);
            sb.append(">");
        }
        return sb.toString();
    }

    public BasicExtAttrValue(final String name, final String value, final Map<String, String> attrValues) {
        if (null == name) {
            throw new IllegalArgumentException("ExtAttrValue name must be non-null");
        }
        this.name = name;
        textValue = value;
        if (null != attrValues) {
            this.attrValues.putAll(attrValues);
        }
    }

    public BasicExtAttrValue(final String name, final String value) {
        this(name, value, null);
    }

    public BasicExtAttrValue(final Iterable<ExtAttrValue> toMerge) {
        this(extractMergedName(StreamSupport.stream(toMerge.spliterator(), false)),
             mergeText(",", StreamSupport.stream(toMerge.spliterator(), false)),
             mergeAttrs(",", StreamSupport.stream(toMerge.spliterator(), false)));
    }

    @SuppressWarnings("unchecked")
    public BasicExtAttrValue(final ExtAttrValue base, final Map<String, String> attrValues) {
        this(base.getName(), base.getText(), Utils.merge(base.getAttrs(), attrValues));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getText() {
        return textValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, String> getAttrs() {
        return Map.copyOf(attrValues);
    }

    /**
     * Adds an attribute to the value element.
     *
     * @param name  The name to set for the attribute element.
     * @param value The value to set for the attribute element.
     */
    public void addAttr(final String name, final String value) {
        if (attrValues.containsKey(name)) {
            throw new IllegalArgumentException("Redefined value attribute " + name);
        }
        attrValues.put(name, value);
    }

    private static String extractMergedName(final Stream<ExtAttrValue> values) {
        final List<String> names = values.map(ExtAttrValue::getName).distinct().toList();
        if (names.size() == 1) {
            return names.getFirst();
        }
        throw new IllegalArgumentException("values have no or multiple names: " + names);
    }

    private static String mergeText(final String separator, final Stream<ExtAttrValue> values) {
        return values.map(ExtAttrValue::getText)
                .filter(Objects::nonNull)
                .filter(Predicate.not(String::isEmpty))
                .collect(Collectors.joining(separator));
    }

    private static Map<String, String> mergeAttrs(final String separator, final Stream<ExtAttrValue> values) {
        final Map<String, Set<String>> vals = values
                .flatMap(v -> v.getAttrs().entrySet().stream())
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        LinkedHashMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toCollection(LinkedHashSet::new))
                ));

        return vals.entrySet().stream()
                .filter(vme -> null != vme.getValue())
                .collect(Collectors.toMap(Map.Entry::getKey, vme -> String.join(separator, vme.getValue())));
    }
}
