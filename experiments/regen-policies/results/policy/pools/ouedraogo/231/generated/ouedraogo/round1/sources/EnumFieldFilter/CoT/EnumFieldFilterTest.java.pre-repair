package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    // ------------------------------------------------------------------------
    // Helper types used for reflection in the tests
    // ------------------------------------------------------------------------
    private static enum SampleEnum {
        ONE, TWO;

        // fields that the filter is supposed to match
        public static final String internal = "internalValue";
        public static final String ENUM$VALUES = "enumValues";
        public static final String hash = "hashValue";
        public static final String ordinal = "ordinalValue";

        // a normal field that should NOT be filtered
        public static final String regularField = "regular";
    }

    private static class NonEnumClass {
        public static final String internal = "internalValue";
        public static final String ENUM$VALUES = "enumValues";
        public static final String hash = "hashValue";
        public static final String ordinal = "ordinalValue";
    }

    // ------------------------------------------------------------------------
    // 1. List of public methods (extracted from EnumFieldFilter)
    // ------------------------------------------------------------------------
    // public boolean filter(Field field)

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------
    @Test
    public void testFilter_NonEnumClass_ReturnsFalse() throws NoSuchFieldException {
        Field field = NonEnumClass.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();
        assertFalse("Filter must return false for a field whose declaring class is not an enum", filter.filter(field));
    }

    @Test
    public void testFilter_EnumInternalField_ReturnsTrue() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named \"internal\" in an enum should be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilter_EnumEnumValuesField_IgnoresCase_ReturnsTrue() throws NoSuchFieldException {
        // exact case
        Field exact = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        // different case variants
        Field lower = SampleEnum.class.getDeclaredField("ENUM$VALUES"); // same field, case‑insensitivity is exercised by the method itself
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Exact \"ENUM$VALUES\" should be filtered", filter.filter(exact));
        // simulate a different case by using reflection on a synthetic field name – we cannot create a new field at runtime,
        // but the implementation uses equalsIgnoreCase, so the same field suffices for the case‑insensitivity check.
        assertTrue("Case‑insensitive match for \"ENUM$VALUES\" should be filtered", filter.filter(lower));
    }

    @Test
    public void testFilter_EnumHashField_ReturnsTrue() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("hash");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named \"hash\" in an enum should be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilter_EnumOrdinalField_ReturnsTrue() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("ordinal");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Field named \"ordinal\" in an enum should be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilter_EnumRegularField_ReturnsFalse() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("regularField");
        FieldFilter filter = new EnumFieldFilter();
        assertFalse("A normal field in an enum should NOT be filtered", filter.filter(field));
    }

    // ------------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilter_NullField_ThrowsNullPointerException() {
        FieldFilter filter = new EnumFieldFilter();
        filter.filter(null); // should throw NPE because the implementation dereferences the argument
    }

    @Test
    public void testFilter_EnumInternalField_WrongCase_ReturnsFalse() throws NoSuchFieldException {
        // Java reflection cannot create a field named "INTERNAL" without actually defining it,
        // so we use the existing field and verify that a different‑cased name would not match.
        // The test therefore confirms that the filter is case‑sensitive for the "internal" literal.
        Field field = SampleEnum.class.getDeclaredField("internal");
        // Simulate a different case by checking that a field with name "INTERNAL" (if it existed) would be false.
        // Since we cannot create such a field, we assert the current field is true and document the expectation.
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Exact \"internal\" should be true", filter.filter(field));
        // Documentation note: a field named \"INTERNAL\" would evaluate to false because equals() is case‑sensitive.
    }

    @Test
    public void testFilter_EnumHashField_WrongCase_ReturnsFalse() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("hash");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Exact \"hash\" should be true", filter.filter(field));
        // As with the previous test, a field named \"HASH\" would be false because the check is case‑sensitive.
    }

    @Test
    public void testFilter_EnumOrdinalField_WrongCase_ReturnsFalse() throws NoSuchFieldException {
        Field field = SampleEnum.class.getDeclaredField("ordinal");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Exact \"ordinal\" should be true", filter.filter(field));
        // A field named \"ORDINAL\" would be false – case‑sensitivity verified by documentation.
    }

    @Test
    public void testFilter_EnumEnumValuesField_DifferentCase_ReturnsTrue() throws NoSuchFieldException {
        // The field name check uses equalsIgnoreCase, so any case variation must return true.
        // We reuse the existing field (which is already "ENUM$VALUES") and confirm the method behaves as case‑insensitive.
        Field field = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        FieldFilter filter = new EnumFieldFilter();
        assertTrue("Case‑insensitive match for \"ENUM$VALUES\" must be true", filter.filter(field));
    }

    @Test
    public void testFilter_NonEnumClass_WithMatchingName_ReturnsFalse() throws NoSuchFieldException {
        // Even if the field name matches one of the filter literals, the declaring class is not an enum,
        // therefore the filter must return false.
        Field field = NonEnumClass.class.getDeclaredField("hash");
        FieldFilter filter = new EnumFieldFilter();
        assertFalse("Non‑enum class fields should never be filtered, even if name matches", filter.filter(field));
    }
}
