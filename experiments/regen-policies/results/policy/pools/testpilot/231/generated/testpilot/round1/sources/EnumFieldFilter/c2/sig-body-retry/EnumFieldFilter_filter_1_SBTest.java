package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_SBTest {

    // Sample enum with a user‑defined field named "internal"
    private enum SampleEnum {
        ONE, TWO;
        // user defined field that should be filtered out
        private int internal;
    }

    // Simple non‑enum class for negative testing
    private static class NonEnum {
        public int something;
    }

    @Test
    public void testFilter() throws Exception {
        EnumFieldFilter filter = new EnumFieldFilter();

        // 1. Field declared in an enum that should be filtered (user defined "internal")
        Field internalField = SampleEnum.class.getDeclaredField("internal");
        assertTrue("Enum field 'internal' should be filtered (true)", filter.filter(internalField));

        // 2. Synthetic enum field "ordinal" should be filtered.
        // The fields "ordinal" and "name" are declared in java.lang.Enum, not in the enum subclass.
        Field ordinalField = Enum.class.getDeclaredField("ordinal");
        assertTrue("Enum field 'ordinal' should be filtered (true)", filter.filter(ordinalField));

        // 3. Enum field that is NOT in the filter list (e.g., "name") should NOT be filtered
        Field nameField = Enum.class.getDeclaredField("name");
        assertFalse("Enum field 'name' should NOT be filtered (false)", filter.filter(nameField));

        // 4. Field from a non‑enum class should never be filtered
        Field somethingField = NonEnum.class.getDeclaredField("something");
        assertFalse("Non‑enum field should NOT be filtered (false)", filter.filter(somethingField));
    }
}
