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
            enum MyEnum { A, B }
            MyEnum enumField;
            String stringField;
        }

        // Obtain the reflective Field objects.
        Field enumField = TestClass.class.getDeclaredField("enumField");
        Field stringField = TestClass.class.getDeclaredField("stringField");

        // Create the filter under test.
        EnumFieldFilter filter = new EnumFieldFilter();

        // The filter should reject enum fields (return false).
        assertFalse("Enum field should be rejected by EnumFieldFilter", filter.filter(enumField));

        // The filter should accept non‑enum fields (return true).
        assertTrue("Non‑enum field should be accepted by EnumFieldFilter", filter.filter(stringField));
    }
}
