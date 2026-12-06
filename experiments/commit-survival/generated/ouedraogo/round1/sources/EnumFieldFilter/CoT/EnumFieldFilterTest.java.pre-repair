package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    /**
     * Sample enum used for reflection based tests.
     */
    private enum SampleEnum {
        A, B;

        // Fields that the EnumFieldFilter is expected to filter out
        public String internal = "internalValue";
        public String hash = "hashValue";
        public String ordinal = "ordinalValue";

        // Field with the exact name the filter checks (case‑insensitive)
        public static final String ENUM$VALUES = "enumValues";
    }

    /**
     * Simple non‑enum class used to verify that the filter never matches fields
     * when the declaring class is not an enum.
     */
    private static class NotAnEnum {
        public String internal;
        public String hash;
        public String ordinal;
        public static final String ENUM$VALUES = "enumValues";
    }

    /**
     * 1. Public method signature extracted from EnumFieldFilter:
     *    public boolean filter(Field field)
     */

    @Test
    public void testFilter_NonEnumField_ReturnsFalse() throws Exception {
        Field field = NotAnEnum.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();

        assertFalse("Filter must return false for fields declared in non‑enum classes",
                filter.filter(field));
    }

    @Test
    public void testFilter_EnumInternalField_ReturnsTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Filter must return true for enum field named \"internal\"",
                filter.filter(field));
    }

    @Test
    public void testFilter_EnumHashField_ReturnsTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("hash");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Filter must return true for enum field named \"hash\"",
                filter.filter(field));
    }

    @Test
    public void testFilter_EnumOrdinalField_ReturnsTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("ordinal");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Filter must return true for enum field named \"ordinal\"",
                filter.filter(field));
    }

    @Test
    public void testFilter_EnumSpecialEnumValuesField_CaseInsensitive_ReturnsTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        FieldFilter filter = new EnumFieldFilter();

        // The filter uses equalsIgnoreCase, so any case variation must be accepted.
        assertTrue("Filter must return true for field named \"ENUM$VALUES\" (case‑insensitive)",
                filter.filter(field));
    }

    @Test(expected = NullPointerException.class)
    public void testFilter_NullField_ThrowsNullPointerException() {
        FieldFilter filter = new EnumFieldFilter();
        // The implementation dereferences the argument immediately, so a NPE is expected.
        filter.filter(null);
    }

    /**
     * Additional edge‑case: a field that has a matching name but is declared in a non‑enum class.
     * The filter should still return false because the declaring class is not an enum.
     */
    @Test
    public void testFilter_MatchingNameInNonEnumClass_ReturnsFalse() throws Exception {
        Field field = NotAnEnum.class.getDeclaredField("ENUM$VALUES");
        FieldFilter filter = new EnumFieldFilter();

        assertFalse("Even if the name matches, the filter must return false when the declaring class is not an enum",
                filter.filter(field));
    }
}
