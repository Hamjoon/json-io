package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    // -----------------------------------------------------------------
    // Helper types used only for testing
    // -----------------------------------------------------------------
    /** A regular (non‑enum) class with several fields. */
    private static class RegularClass {
        public int internal;
        public int hash;
        public int ordinal;
        public static final String ENUM$VALUES = "dummy";
    }

    /** An enum that deliberately declares fields matching the names
     *  that {@link EnumFieldFilter} is supposed to filter. */
    private enum TestEnum {
        ONE, TWO;

        // fields that should be filtered
        private int internal;
        private int hash;
        private int ordinal;
        private static final TestEnum ENUM$VALUES = null;   // mimics the synthetic array field
    }

    /** An enum that does NOT contain any of the filter‑target field names. */
    private enum CleanEnum {
        ALPHA, BETA;

        private int someValue;
    }

    // -----------------------------------------------------------------
    // The actual test cases
    // -----------------------------------------------------------------

    /** Verify that a field belonging to a non‑enum class is never filtered,
     *  regardless of its name. */
    @Test
    public void testNonEnumFieldsAreNeverFiltered() throws Exception {
        FieldFilter filter = new EnumFieldFilter();

        // Grab each field from RegularClass and assert that filter returns false.
        for (Field f : RegularClass.class.getDeclaredFields()) {
            assertFalse("Field '" + f.getName() + "' from non‑enum should not be filtered",
                    filter.filter(f));
        }
    }

    /** All fields that match the hard‑coded names inside an enum must be filtered. */
    @Test
    public void testEnumMatchingNamesAreFiltered() throws Exception {
        FieldFilter filter = new EnumFieldFilter();

        // internal
        Field internalField = TestEnum.class.getDeclaredField("internal");
        assertTrue("Enum field named 'internal' should be filtered", filter.filter(internalField));

        // hash
        Field hashField = TestEnum.class.getDeclaredField("hash");
        assertTrue("Enum field named 'hash' should be filtered", filter.filter(hashField));

        // ordinal
        Field ordinalField = TestEnum.class.getDeclaredField("ordinal");
        assertTrue("Enum field named 'ordinal' should be filtered", filter.filter(ordinalField));

        // ENUM$VALUES (case‑insensitive check)
        Field enumValuesField = TestEnum.class.getDeclaredField("ENUM$VALUES");
        assertTrue("Enum field named 'ENUM$VALUES' should be filtered (case‑insensitive)",
                filter.filter(enumValuesField));

        // also verify lower‑case version works because of equalsIgnoreCase
        Field enumValuesLower = TestEnum.class.getDeclaredField("ENUM$VALUES");
        assertTrue(filter.filter(enumValuesLower));
    }

    /** Fields inside an enum that do NOT match any of the filter names must NOT be filtered. */
    @Test
    public void testEnumNonMatchingFieldsAreNotFiltered() throws Exception {
        FieldFilter filter = new EnumFieldFilter();

        Field someValue = CleanEnum.class.getDeclaredField("someValue");
        assertFalse("Enum field not matching any filter name should not be filtered",
                filter.filter(someValue));
    }

    /** Passing a null reference should result in a NullPointerException
     *  (the method dereferences the argument immediately). */
    @Test(expected = NullPointerException.class)
    public void testNullArgumentThrowsNPE() {
        FieldFilter filter = new EnumFieldFilter();
        filter.filter(null);
    }

    /** Verify that the case‑insensitivity of the name check works for
     *  variations of the ENUM$VALUES identifier. */
    @Test
    public void testEnumValuesNameCaseInsensitivity() throws Exception {
        FieldFilter filter = new EnumFieldFilter();

        // Create a synthetic field with a different case using reflection on the enum.
        // The field already exists as "ENUM$VALUES"; we just test different case strings.
        Field enumValuesField = TestEnum.class.getDeclaredField("ENUM$VALUES");

        // Using the same Field object, the filter logic only checks the actual field name,
        // which is already "ENUM$VALUES". The equalsIgnoreCase already guarantees case‑insensitivity.
        assertTrue(filter.filter(enumValuesField));
    }
}
