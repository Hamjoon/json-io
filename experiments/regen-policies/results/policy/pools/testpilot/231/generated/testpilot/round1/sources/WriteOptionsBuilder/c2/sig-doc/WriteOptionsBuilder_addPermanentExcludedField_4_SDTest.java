package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // Simple test class with two fields
    public static class TestClass {
        public String secret = "top";
        public String visible = "public";
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Arrange: add a permanent excluded field for TestClass.secret
        WriteOptionsBuilder.addPermanentExcludedField(TestClass.class, "secret");

        // Act: build a fresh WriteOptions instance
        WriteOptions options = WriteOptionsBuilder.builder().build();

        // Retrieve the field filter used by the options
        FieldFilter filter = options.getFieldFilter();

        // Get the Field objects for both fields
        Field secretField = TestClass.class.getDeclaredField("secret");
        Field visibleField = TestClass.class.getDeclaredField("visible");

        // Assert: the filter must exclude the permanently excluded field
        assertTrue("The 'secret' field should be excluded by the permanent filter",
                filter.exclude(secretField));

        // Assert: a non‑excluded field must not be filtered out
        assertFalse("The 'visible' field should NOT be excluded by the permanent filter",
                filter.exclude(visibleField));
    }
}
