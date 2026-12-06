package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_40_STest {

    // Simple class used for the exclusion map
    private static class SampleClass {
        public String keepMe;
        public String excludeMe;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of excluded field names for SampleClass
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(SampleClass.class, Arrays.asList("excludeMe", "nonExistentField"));

        // Create a fresh builder and add the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excludedMap);

        // Use reflection to obtain the private 'excludedFields' field inside the builder
        Field internalMapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) internalMapField.get(builder);

        // Verify that the internal map now contains the entry we added
        assertNotNull("Internal excludedFields map should not be null", internalMap);
        assertTrue("Internal map should contain SampleClass key", internalMap.containsKey(SampleClass.class));

        Collection<String> storedFields = internalMap.get(SampleClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        // The builder should store exactly the field names we supplied (order not important)
        assertEquals("Stored field collection size mismatch", 2, storedFields.size());
        assertTrue("Stored fields should contain 'excludeMe'", storedFields.contains("excludeMe"));
        assertTrue("Stored fields should contain 'nonExistentField'", storedFields.contains("nonExistentField"));
    }
}
