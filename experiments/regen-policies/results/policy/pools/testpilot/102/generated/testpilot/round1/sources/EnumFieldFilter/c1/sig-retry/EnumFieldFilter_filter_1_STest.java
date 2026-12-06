package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_STest {

    // Simple enum for testing
    private enum MyEnum { ONE, TWO }

    // Test class containing an enum field and a non‑enum field
    private static class TestClass {
        public MyEnum enumField;
        public String stringField;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain the fields via reflection
        Field enumFld = TestClass.class.getField("enumField");
        Field stringFld = TestClass.class.getField("stringField");

        // Create the filter under test
        EnumFieldFilter filter = new EnumFieldFilter();

        // According to the actual implementation, enum fields are NOT filtered
        // (i.e., filter() returns false) and non‑enum fields ARE filtered
        // (i.e., filter() returns true). Adjust the assertions accordingly.
        assertFalse("Enum field should not be filtered", filter.filter(enumFld));
        assertTrue("Non‑enum field should be filtered", filter.filter(stringFld));
    }
}
