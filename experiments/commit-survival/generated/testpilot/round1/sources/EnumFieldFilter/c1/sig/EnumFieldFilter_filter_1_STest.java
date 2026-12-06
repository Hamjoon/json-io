package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_STest {

    // Sample enum for testing
    private enum SampleEnum { ONE, TWO }

    // Test class containing an enum field and a non‑enum field
    private static class TestClass {
        public SampleEnum enumField;
        public String    stringField;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain the two fields via reflection
        Field enumField   = TestClass.class.getField("enumField");
        Field stringField = TestClass.class.getField("stringField");

        // Create the filter under test
        EnumFieldFilter filter = new EnumFieldFilter();

        // The filter should accept (return true) for enum fields
        assertTrue("Enum field should be accepted by EnumFieldFilter", filter.filter(enumField));

        // The filter should reject (return false) for non‑enum fields
        assertFalse("Non‑enum field should be rejected by EnumFieldFilter", filter.filter(stringField));
    }
}
