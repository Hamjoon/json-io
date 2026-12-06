package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_SBTest {

    // A test enum that deliberately declares fields matching the filter criteria
    private static enum TestEnum {
        A, B;

        // Fields that should be filtered (i.e., filter() returns true)
        public static final String internal = "internalValue";
        public static final String ENUM$VALUES = "enumValues";
        public static final String hash = "hashValue";
        public static final String ordinal = "ordinalValue";

        // A field that should NOT be filtered
        public static final String normal = "normalValue";
    }

    // A non‑enum class used to verify that the filter returns false for non‑enum types
    private static class NotEnum {
        public String internal;
    }

    @Test
    public void testFilter() throws Exception {
        EnumFieldFilter filter = new EnumFieldFilter();

        // Fields that must be filtered out (filter returns true)
        String[] filteredNames = {"internal", "ENUM$VALUES", "hash", "ordinal"};
        for (String name : filteredNames) {
            Field f = TestEnum.class.getDeclaredField(name);
            assertTrue("Field '" + name + "' should be filtered (true)", filter.filter(f));
        }

        // Field that must NOT be filtered (filter returns false)
        Field normalField = TestEnum.class.getDeclaredField("normal");
        assertFalse("Field 'normal' should NOT be filtered (false)", filter.filter(normalField));

        // Any field from a non‑enum class must return false regardless of name
        Field nonEnumField = NotEnum.class.getDeclaredField("internal");
        assertFalse("Field from non‑enum class should NOT be filtered (false)", filter.filter(nonEnumField));
    }
}
