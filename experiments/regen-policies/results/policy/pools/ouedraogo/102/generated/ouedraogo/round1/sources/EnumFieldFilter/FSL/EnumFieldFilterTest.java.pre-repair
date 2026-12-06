package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    // ----------------------------------------------------------------------
    // Helper types used for the tests
    // ----------------------------------------------------------------------
    /** Simple enum that contains a variety of fields that the filter should examine. */
    private enum SampleEnum {
        A, B;

        // Fields that the filter is supposed to recognise
        public static final String internal = "internal";
        public static final SampleEnum[] ENUM$VALUES = values(); // name matches filter (case‑insensitive)
        public static final int hash = 123;
        public static final int ordinal = 456;

        // A regular field that should NOT be filtered
        public static final String normal = "normal";
    }

    /** A regular (non‑enum) class with a field that would otherwise match the filter name. */
    private static class NotEnum {
        public String internal;
    }

    // ----------------------------------------------------------------------
    // Tests
    // ----------------------------------------------------------------------

    @Test
    public void filterReturnsTrueForInternalField() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named 'internal' in an enum should be filtered (return true).", filter.filter(field));
    }

    @Test
    public void filterReturnsTrueForEnumValuesFieldRegardlessOfCase() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named 'ENUM$VALUES' (any case) in an enum should be filtered.", filter.filter(field));
    }

    @Test
    public void filterReturnsTrueForHashField() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("hash");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named 'hash' in an enum should be filtered.", filter.filter(field));
    }

    @Test
    public void filterReturnsTrueForOrdinalField() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("ordinal");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named 'ordinal' in an enum should be filtered.", filter.filter(field));
    }

    @Test
    public void filterReturnsFalseForNonSpecialEnumField() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("normal");
        FieldFilter filter = new EnumFieldFilter();
        assertFalse("A normal field in an enum should NOT be filtered.", filter.filter(field));
    }

    @Test
    public void filterReturnsFalseForFieldInNonEnumClass() throws NoSuchFieldException {
        Field field = NotEnum.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();
        assertFalse("Fields in a non‑enum class should never be filtered, even if name matches.", filter.filter(field));
    }

    @Test
    public void filterHandlesAllEnumFieldsConsistently() throws NoSuchFieldException {
        FieldFilter filter = new EnumFieldFilter();

        // Collect all declared fields of SampleEnum and verify the expected outcome for each.
        for (Field f : SampleEnum.class.getDeclaredFields()) {
            String name = f.getName();
            boolean expected = "internal".equals(name) ||
                               "ENUM$VALUES".equalsIgnoreCase(name) ||
                               "hash".equals(name) ||
                               "ordinal".equals(name);
            assertEquals("Unexpected filter result for field: " + name, expected, filter.filter(f));
        }
    }
}
