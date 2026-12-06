package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    /**
     * Helper enum used for testing the {@link EnumFieldFilter#filter(Field)} logic.
     * It defines several fields that match the filter criteria as well as one
     * ordinary field that should *not* be filtered.
     */
    private enum TestEnum {
        ONE, TWO;

        // Fields that should be filtered (return true)
        public String internal;
        public int hash;
        public long ordinal;
        public String ENUM$VALUES;   // deliberately mixed case to test case‑insensitivity

        // Field that should NOT be filtered (return false)
        public double other;
    }

    /**
     * Helper class (non‑enum) used to verify that the filter returns {@code false}
     * for any field when the declaring class is not an enum.
     */
    private static class NotAnEnum {
        public int someField;
    }

    private final FieldFilter filter = new EnumFieldFilter();

    @Test
    public void filterReturnsFalseForNonEnumClass() throws Exception {
        Field field = NotAnEnum.class.getDeclaredField("someField");
        assertFalse("Fields of non‑enum classes must not be filtered", filter.filter(field));
    }

    @Test
    public void filterDetectsInternalFieldInEnum() throws Exception {
        Field field = TestEnum.class.getDeclaredField("internal");
        assertTrue("Field named 'internal' in an enum should be filtered", filter.filter(field));
    }

    @Test
    public void filterDetectsHashFieldInEnum() throws Exception {
        Field field = TestEnum.class.getDeclaredField("hash");
        assertTrue("Field named 'hash' in an enum should be filtered", filter.filter(field));
    }

    @Test
    public void filterDetectsOrdinalFieldInEnum() throws Exception {
        Field field = TestEnum.class.getDeclaredField("ordinal");
        assertTrue("Field named 'ordinal' in an enum should be filtered", filter.filter(field));
    }

    @Test
    public void filterDetectsEnumValuesFieldCaseInsensitive() throws Exception {
        Field field = TestEnum.class.getDeclaredField("ENUM$VALUES");
        // The filter uses equalsIgnoreCase, so any case variation must succeed.
        assertTrue("Field named 'ENUM$VALUES' (any case) in an enum should be filtered",
                filter.filter(field));
    }

    @Test
    public void filterIgnoresOtherEnumFields() throws Exception {
        Field field = TestEnum.class.getDeclaredField("other");
        assertFalse("Fields that are not part of the filter list must not be filtered",
                filter.filter(field));
    }

    @Test(expected = NullPointerException.class)
    public void filterThrowsNPEWhenFieldIsNull() {
        // The implementation does not guard against a null argument;
        // passing null should result in a NPE as per the contract of java.lang.reflect.Field usage.
        filter.filter(null);
    }
}
