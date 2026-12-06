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

        // According to the current implementation, enum fields are *not* filtered out
        // (filter returns true) while non‑enum fields are filtered out (filter returns false).
        assertTrue("Enum field should not be filtered", filter.filter(enumField));

        // Non‑enum fields should be filtered out.
        assertFalse("Non‑enum field should be filtered", filter.filter(stringField));
    }
}
