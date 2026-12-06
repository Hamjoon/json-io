package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_35_STest {

    /** Simple POJO used for the test. */
    static class Sample {
        public int included;
        public int excluded;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange – create a builder and add a single included field for Sample
        // The original test used WriteOptionsBuilder.builder() which does not exist.
        // Use the public constructor instead.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(Sample.class, "included");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the internal map of included fields contains the expected entry
        // The field is private; use reflection to obtain it.
        Field mapField = options.getClass().getDeclaredField("includedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        assertNotNull("The includedFields map should be non‑null", includedMap);
        assertTrue("The map should contain an entry for Sample.class", includedMap.containsKey(Sample.class));

        Set<String> fields = includedMap.get(Sample.class);
        assertNotNull("The field set for Sample should be non‑null", fields);
        assertEquals("Exactly one field should be recorded as included", 1, fields.size());
        assertTrue("The field set should contain the name 'included'", fields.contains("included"));
        assertFalse("The field set should not contain the name 'excluded'", fields.contains("excluded"));
    }
}
