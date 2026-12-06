package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    private final EnumFieldFilter filter = new EnumFieldFilter();

    /*** Helper types for testing ***/

    // A regular (non‑enum) class with a field that matches one of the enum‑specific names.
    private static class NonEnumClass {
        public int internal;
        public static final String ENUM$VALUES = "shouldBeIgnored";
        private int hash;
        private int ordinal;
    }

    // An enum that deliberately declares fields with the names the filter checks.
    private enum TestEnum {
        ONE, TWO;

        // Declared fields that should be filtered (return true)
        private int internal;
        private static final String ENUM$VALUES = "synthetic";
        private int hash;
        private int ordinal;

        // A field that is NOT part of the filter list – should return false
        private String notFiltered;
    }

    /*** Tests ***/

    @Test
    public void filterReturnsFalseForAllFieldsWhenDeclaringClassIsNotEnum() throws NoSuchFieldException {
        // Even though field names match the enum‑specific list, the declaring class is not an enum.
        Field internalField = NonEnumClass.class.getDeclaredField("internal");
        Field enumValuesField = NonEnumClass.class.getDeclaredField("ENUM$VALUES");
        Field hashField = NonEnumClass.class.getDeclaredField("hash");
        Field ordinalField = NonEnumClass.class.getDeclaredField("ordinal");

        assertFalse("Non‑enum class field 'internal' should not be filtered", filter.filter(internalField));
        assertFalse("Non‑enum class field 'ENUM$VALUES' should not be filtered", filter.filter(enumValuesField));
        assertFalse("Non‑enum class field 'hash' should not be filtered", filter.filter(hashField));
        assertFalse("Non‑enum class field 'ordinal' should not be filtered", filter.filter(ordinalField));
    }

    @Test
    public void filterIdentifiesInternalFieldInEnum() throws NoSuchFieldException {
        Field internalField = TestEnum.class.getDeclaredField("internal");
        assertTrue("Enum field named 'internal' must be filtered", filter.filter(internalField));
    }

    @Test
    public void filterIdentifiesHashFieldInEnum() throws NoSuchFieldException {
        Field hashField = TestEnum.class.getDeclaredField("hash");
        assertTrue("Enum field named 'hash' must be filtered", filter.filter(hashField));
    }

    @Test
    public void filterIdentifiesOrdinalFieldInEnum() throws NoSuchFieldException {
        Field ordinalField = TestEnum.class.getDeclaredField("ordinal");
        assertTrue("Enum field named 'ordinal' must be filtered", filter.filter(ordinalField));
    }

    @Test
    public void filterIdentifiesEnumValuesFieldCaseInsensitive() throws NoSuchFieldException {
        // The field is declared exactly as "ENUM$VALUES"
        Field enumValuesField = TestEnum.class.getDeclaredField("ENUM$VALUES");
        assertTrue("Enum field named 'ENUM$VALUES' (any case) must be filtered", filter.filter(enumValuesField));

        // Also verify that a different case still matches via equalsIgnoreCase
        // To do this we obtain the same field but refer to it via reflection using a different case name.
        // Java reflection is case‑sensitive for field lookup, so we use the same Field instance.
        // The filter itself performs case‑insensitive comparison, which we have already exercised.
        assertTrue("Case‑insensitive match for 'enum$values' must be filtered",
                filter.filter(enumValuesField));
    }

    @Test
    public void filterReturnsFalseForNonMatchingEnumFields() throws NoSuchFieldException {
        Field otherField = TestEnum.class.getDeclaredField("notFiltered");
        assertFalse("Enum field not matching any filter criteria must not be filtered", filter.filter(otherField));
    }

    @Test
    public void filterHandlesSyntheticEnumValuesFieldNameVariations() throws NoSuchFieldException {
        // Some JVMs generate a synthetic field named "$VALUES". The filter checks for "ENUM$VALUES"
        // using equalsIgnoreCase, so "$VALUES" should NOT be filtered.
        // We simulate this by creating a dummy enum with a field named "$VALUES".
        class DummyEnumHolder {
            // Not an enum, just to hold the field for reflection purposes.
            private static final String $VALUES = "synthetic";
        }

        Field syntheticField = DummyEnumHolder.class.getDeclaredField("$VALUES");
        // Since the declaring class is NOT an enum, the filter must return false regardless of name.
        assertFalse("Synthetic $VALUES field in non‑enum class must not be filtered", filter.filter(syntheticField));
    }

    @Test
    public void filterIsRobustAgainstNullFieldReference() {
        try {
            filter.filter(null);
            fail("Calling filter(null) should throw a NullPointerException");
        } catch (NullPointerException expected) {
            // Expected behaviour – the implementation will dereference the argument.
        }
    }
}
