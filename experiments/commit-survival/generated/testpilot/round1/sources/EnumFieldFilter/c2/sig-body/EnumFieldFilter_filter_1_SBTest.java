package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_SBTest {

    // Simple enum with fields that match the filter criteria and one that does not.
    private enum TestEnum {
        A, B;

        // fields that should be filtered (return true)
        private int internal;
        private int hash;
        private int ordinal;
        private int ENUM$VALUES;

        // field that should NOT be filtered (return false)
        private int other;
    }

    // Regular (non‑enum) class with a field that would otherwise match the name filter.
    private static class NotAnEnum {
        private int internal;
    }

    @Test
    public void testFilter() throws Exception {
        EnumFieldFilter filter = new EnumFieldFilter();

        // ----- Enum fields that must be filtered (true) -----
        Field internalField = TestEnum.class.getDeclaredField("internal");
        Field hashField = TestEnum.class.getDeclaredField("hash");
        Field ordinalField = TestEnum.class.getDeclaredField("ordinal");
        Field enumValuesField = TestEnum.class.getDeclaredField("ENUM$VALUES");

        assertTrue("Field 'internal' of an enum should be filtered", filter.filter(internalField));
        assertTrue("Field 'hash' of an enum should be filtered", filter.filter(hashField));
        assertTrue("Field 'ordinal' of an enum should be filtered", filter.filter(ordinalField));
        assertTrue("Field 'ENUM$VALUES' of an enum should be filtered", filter.filter(enumValuesField));

        // ----- Enum field that must NOT be filtered (false) -----
        Field otherField = TestEnum.class.getDeclaredField("other");
        assertFalse("Field 'other' of an enum should NOT be filtered", filter.filter(otherField));

        // ----- Non‑enum field with a matching name must NOT be filtered (false) -----
        Field nonEnumInternal = NotAnEnum.class.getDeclaredField("internal");
        assertFalse("Field 'internal' of a non‑enum class should NOT be filtered", filter.filter(nonEnumInternal));
    }
}
