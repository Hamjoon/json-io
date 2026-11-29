package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_STest {

    // Simple enum for testing
    private enum SampleEnum { ONE, TWO }

    // Class containing both an enum field and a non‑enum field
    private static class TestClass {
        public SampleEnum enumField;
        public String nonEnumField;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain the two fields via reflection
        Field enumFld = TestClass.class.getField("enumField");
        Field nonEnumFld = TestClass.class.getField("nonEnumField");

        // Create the filter under test
        FieldFilter filter = new EnumFieldFilter();

        // Enum fields should be filtered out (filter returns true)
        assertTrue("Enum field should be filtered out", filter.filter(enumFld));

        // Non‑enum fields should NOT be filtered out (filter returns false)
        assertFalse("Non‑enum field should not be filtered out", filter.filter(nonEnumFld));
    }
}
