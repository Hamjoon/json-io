package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_SBTest {

    // Sample enum with a custom field named "internal" and another normal field.
    private enum SampleEnum {
        ONE;
        private int internal;
        private int other;
    }

    // Sample enum that explicitly declares a field named "ENUM$VALUES" to test case‑insensitivity.
    private enum SampleEnumWithValues {
        ONE;
        public static final SampleEnumWithValues[] ENUM$VALUES = null;
    }

    // Regular (non‑enum) class with a field named "internal".
    private static class RegularClass {
        public int internal;
    }

    @Test
    public void testFilter() throws Exception {
        EnumFieldFilter filter = new EnumFieldFilter();

        // 1. Enum field named "internal" → should be filtered (true)
        Field internalField = SampleEnum.class.getDeclaredField("internal");
        assertTrue("Enum field 'internal' should be filtered", filter.filter(internalField));

        // 2. Enum field with a non‑filtered name → should not be filtered (false)
        Field otherField = SampleEnum.class.getDeclaredField("other");
        assertFalse("Enum field 'other' should not be filtered", filter.filter(otherField));

        // 3. Synthetic enum field "ordinal" → should be filtered (true)
        // The "ordinal" field is declared in java.lang.Enum, not in the enum subclass.
        Field ordinalField = Enum.class.getDeclaredField("ordinal");
        assertTrue("Synthetic enum field 'ordinal' should be filtered", filter.filter(ordinalField));

        // 4. Explicitly declared field "ENUM$VALUES" (case‑insensitive match) → should be filtered (true)
        Field enumValuesField = SampleEnumWithValues.class.getDeclaredField("ENUM$VALUES");
        assertTrue("Enum field 'ENUM$VALUES' should be filtered (case‑insensitive)", filter.filter(enumValuesField));

        // 5. Non‑enum class field named "internal" → should not be filtered (false)
        Field regularInternal = RegularClass.class.getDeclaredField("internal");
        assertFalse("Non‑enum field 'internal' should not be filtered", filter.filter(regularInternal));
    }
}
