package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    // ----------------------------------------------------------------------
    // Helper enums / classes used for reflection in the tests
    // ----------------------------------------------------------------------
    private enum SampleEnum {
        ONE, TWO;

        // Fields that the filter is supposed to recognise
        public static final String internal = "internalValue";
        public static final String ENUM$VALUES = "enumValues";
        public static final String hash = "hashValue";
        public static final String ordinal = "ordinalValue";

        // A field that should NOT be filtered
        public static final String other = "otherValue";
    }

    private static class SampleClass {
        public static final String internal = "internalValue";
        public static final String ENUM$VALUES = "enumValues";
        public static final String hash = "hashValue";
        public static final String ordinal = "ordinalValue";
        public static final String other = "otherValue";
    }

    private final FieldFilter filter = new EnumFieldFilter();

    // ----------------------------------------------------------------------
    // Tests for enum fields that must be filtered (i.e., filter returns true)
    // ----------------------------------------------------------------------
    @Test
    public void testEnumSpecificFieldsAreFiltered() throws Exception {
        // internal
        Field internalField = SampleEnum.class.getDeclaredField("internal");
        assertTrue("Field 'internal' of an enum should be filtered",
                filter.filter(internalField));

        // ENUM$VALUES – exact case
        Field enumValuesField = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        assertTrue("Field 'ENUM$VALUES' of an enum should be filtered (exact case)",
                filter.filter(enumValuesField));

        // enum$values – different case (ignoreCase)
        Field enumValuesLower = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        // Rename via reflection is not possible, so we obtain the same field and test case‑insensitivity
        // by invoking the filter with a field whose name we artificially change via a wrapper.
        Field caseInsensitiveField = new FieldWrapper(enumValuesLower, "enum$values");
        assertTrue("Field name comparison must be case‑insensitive for 'ENUM$VALUES'",
                filter.filter(caseInsensitiveField));

        // hash
        Field hashField = SampleEnum.class.getDeclaredField("hash");
        assertTrue("Field 'hash' of an enum should be filtered",
                filter.filter(hashField));

        // ordinal
        Field ordinalField = SampleEnum.class.getDeclaredField("ordinal");
        assertTrue("Field 'ordinal' of an enum should be filtered",
                filter.filter(ordinalField));
    }

    // ----------------------------------------------------------------------
    // Tests for enum fields that must NOT be filtered (i.e., filter returns false)
    // ----------------------------------------------------------------------
    @Test
    public void testEnumOtherFieldsAreNotFiltered() throws Exception {
        Field otherField = SampleEnum.class.getDeclaredField("other");
        assertFalse("Field 'other' of an enum should NOT be filtered",
                filter.filter(otherField));
    }

    // ----------------------------------------------------------------------
    // Tests for non‑enum classes – no field should be filtered regardless of name
    // ----------------------------------------------------------------------
    @Test
    public void testNonEnumFieldsAreNeverFiltered() throws Exception {
        // internal
        Field internal = SampleClass.class.getDeclaredField("internal");
        assertFalse("Field 'internal' of a non‑enum should NOT be filtered",
                filter.filter(internal));

        // ENUM$VALUES
        Field enumValues = SampleClass.class.getDeclaredField("ENUM$VALUES");
        assertFalse("Field 'ENUM$VALUES' of a non‑enum should NOT be filtered",
                filter.filter(enumValues));

        // hash
        Field hash = SampleClass.class.getDeclaredField("hash");
        assertFalse("Field 'hash' of a non‑enum should NOT be filtered",
                filter.filter(hash));

        // ordinal
        Field ordinal = SampleClass.class.getDeclaredField("ordinal");
        assertFalse("Field 'ordinal' of a non‑enum should NOT be filtered",
                filter.filter(ordinal));

        // other
        Field other = SampleClass.class.getDeclaredField("other");
        assertFalse("Field 'other' of a non‑enum should NOT be filtered",
                filter.filter(other));
    }

    // ----------------------------------------------------------------------
    // Utility wrapper to simulate a Field with a custom name (used for case‑insensitivity test)
    // ----------------------------------------------------------------------
    private static class FieldWrapper extends Field {
        private final Field delegate;
        private final String overriddenName;

        FieldWrapper(Field delegate, String overriddenName) {
            super(delegate.getDeclaringClass(), overriddenName, delegate.getType(),
                  delegate.getModifiers(), 0, delegate.getSignature(),
                  delegate.getAnnotations(), delegate.getDeclaredAnnotations());
            this.delegate = delegate;
            this.overriddenName = overriddenName;
        }

        @Override
        public String getName() {
            return overriddenName;
        }

        // Delegate everything else to the original field
        @Override
        public Class<?> getDeclaringClass() {
            return delegate.getDeclaringClass();
        }

        @Override
        public Class<?> getType() {
            return delegate.getType();
        }

        @Override
        public Object get(Object obj) throws IllegalAccessException {
            return delegate.get(obj);
        }

        // Additional delegate methods can be added if needed, but for this test only
        // getName, getDeclaringClass and getType are required.
    }
}
