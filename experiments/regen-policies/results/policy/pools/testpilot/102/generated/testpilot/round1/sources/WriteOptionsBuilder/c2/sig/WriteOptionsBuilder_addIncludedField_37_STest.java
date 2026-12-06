package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_37_STest {

    /** Simple POJO used for the test. */
    public static class TestClass {
        public int field;
        private String hidden;
    }

    @Test
    public void testAddIncludedField() {
        // -----------------------------------------------------------------
        // Positive case – add a valid field and verify it appears in the
        // built WriteOptions.
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(TestClass.class, "field");

        WriteOptions options = builder.build();
        Map<Class<?>, Set<String>> includedMap = options.getIncludedFields();

        assertNotNull("Included‑fields map must not be null", includedMap);
        assertTrue("Map must contain the test class as a key", includedMap.containsKey(TestClass.class));

        Set<String> fields = includedMap.get(TestClass.class);
        assertNotNull("Field set for the test class must not be null", fields);
        assertTrue("Field set must contain the added field name", fields.contains("field"));

        // -----------------------------------------------------------------
        // Negative case – attempting to add a non‑existent field should
        // result in an IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            builder.addIncludedField(TestClass.class, "nonExistentField");
            fail("Expected IllegalArgumentException when adding a field that does not exist");
        } catch (IllegalArgumentException expected) {
            // Expected path – the exception message should mention the missing field.
            assertThat(expected.getMessage(),
                    org.hamcrest.Matchers.containsString("nonExistentField"));
        }
    }
}
