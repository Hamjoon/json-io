package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_SBTest {

    // Sample enum with fields that should be filtered and fields that should not.
    private enum SampleEnum {
        A, B;
        // Fields that the filter is expected to return true for
        private int internal;
        private int hash;
        private int ordinal;
        // A normal field that should not be filtered
        private int normalField;
    }

    // Non‑enum class to verify that the filter always returns false for it.
    private static class NotAnEnum {
        private int internal;
    }

    @Test
    public void testFilter() throws Exception {
        EnumFieldFilter filter = new EnumFieldFilter();

        // Verify behavior on the enum type
        for (Field field : SampleEnum.class.getDeclaredFields()) {
            String name = field.getName();
            boolean expected = "internal".equals(name)
                    || "ENUM$VALUES".equalsIgnoreCase(name)
                    || "hash".equals(name)
                    || "ordinal".equals(name);
            assertEquals("Field '" + name + "' produced unexpected filter result.", expected, filter.filter(field));
        }

        // Verify that a non‑enum class never matches
        for (Field field : NotAnEnum.class.getDeclaredFields()) {
            assertFalse("Non‑enum field '" + field.getName() + "' should not be filtered.", filter.filter(field));
        }
    }
}
