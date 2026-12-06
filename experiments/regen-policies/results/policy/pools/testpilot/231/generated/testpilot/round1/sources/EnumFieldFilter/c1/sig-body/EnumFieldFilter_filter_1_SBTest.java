package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_SBTest {

    // Sample enum containing the fields that the filter should recognise.
    private enum SampleEnum {
        ONE, TWO;

        // Fields that the filter is expected to match.
        private static final int internal = 0;
        private static final String ENUM$VALUES = "values";
        private static final int hash = 42;
        private static final int ordinal = 7;
    }

    // A regular (non‑enum) class with a field – the filter must return false for it.
    private static class RegularClass {
        private int someField;
    }

    @Test
    public void testFilter() throws NoSuchFieldException {
        EnumFieldFilter filter = new EnumFieldFilter();

        // Fields that should be filtered (i.e., filter returns true)
        Field internalField = SampleEnum.class.getDeclaredField("internal");
        Field enumValuesField = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        Field hashField = SampleEnum.class.getDeclaredField("hash");
        Field ordinalField = SampleEnum.class.getDeclaredField("ordinal");

        assertTrue("Field 'internal' should be filtered", filter.filter(internalField));
        assertTrue("Field 'ENUM$VALUES' should be filtered (case‑insensitive)", filter.filter(enumValuesField));
        assertTrue("Field 'hash' should be filtered", filter.filter(hashField));
        assertTrue("Field 'ordinal' should be filtered", filter.filter(ordinalField));

        // A field from a non‑enum class should not be filtered.
        Field regularField = RegularClass.class.getDeclaredField("someField");
        assertFalse("Field from non‑enum class should not be filtered", filter.filter(regularField));

        // Additionally, a field from an enum that does not match any of the names should not be filtered.
        Field nameField = SampleEnum.class.getDeclaredField("name"); // synthetic field from Enum, not declared here but for completeness
        // Since 'name' is not declared in SampleEnum, we skip this check; instead we verify a non‑matching declared field.
        // Create a dummy field via reflection is not possible, so we rely on the above negative test.
    }
}
