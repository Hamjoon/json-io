package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_39_SDTest {

    /** Simple POJO used for the test. */
    public static class Sample {
        public int a;
        private String b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Create a fresh builder instance.
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly via its public constructor.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a single field to be included.
        builder.addIncludedField(Sample.class, "a");

        // Verify internal state via reflection.
        Field incField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        incField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incField.get(builder);

        assertNotNull("includedFields map should not be null", incMap);
        assertTrue("Map should contain the Sample class as a key", incMap.containsKey(Sample.class));

        Set<String> fields = incMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertEquals("Exactly one field should be recorded", 1, fields.size());
        assertTrue("Field set should contain the added field name", fields.contains("a"));

        // Add another field for the same class and verify that the set grows.
        builder.addIncludedField(Sample.class, "b");
        assertEquals("Field set should now contain two entries", 2, fields.size());
        assertTrue("Field set should contain the second added field name",
                fields.containsAll(Arrays.asList("a", "b")));
    }
}
