package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilter_filter_1_STest {

    @Test
    public void testFilter() throws Exception {
        // A simple class containing an enum field and a non‑enum field.
        class TestClass {
            public enum MyEnum { A, B }
            public MyEnum enumField;
            public String stringField;
        }

        // Obtain the reflective Field objects.
        Field enumField = TestClass.class.getField("enumField");
        Field stringField = TestClass.class.getField("stringField");

        // Create the filter under test.
        EnumFieldFilter filter = new EnumFieldFilter();

        // Enum fields should be filtered out (i.e., filter returns false).
        assertFalse("Enum field should be filtered out", filter.filter(enumField));

        // Non‑enum fields should pass the filter (i.e., filter returns true).
        assertTrue("Non‑enum field should not be filtered", filter.filter(stringField));
    }
}
