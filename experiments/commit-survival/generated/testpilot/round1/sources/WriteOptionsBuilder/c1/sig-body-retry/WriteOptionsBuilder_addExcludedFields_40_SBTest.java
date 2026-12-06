package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_40_SBTest {

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of excluded field names per class
        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(String.class, Arrays.asList("value", "bytes"));
        excludedMap.put(Integer.class, Collections.singleton("value"));

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addExcludedFields(excludedMap);

        // Verify fluent API (the same instance is returned)
        assertSame("addExcludedFields should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the excluded fields are stored there
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores the excluded fields
        // (the field name in WriteOptions is "excludedFields")
        Field field = WriteOptions.class.getDeclaredField("excludedFields");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap =
                (Map<Class<?>, Collection<String>>) field.get(options);

        // The internal map must contain exactly the entries we added
        assertEquals("Internal excluded fields map size mismatch", excludedMap.size(), internalMap.size());

        // Verify each entry – the builder may store a mutable copy, so compare contents irrespective of order
        for (Map.Entry<Class<?>, Collection<String>> entry : excludedMap.entrySet()) {
            Collection<String> expected = entry.getValue();
            Collection<String> actual = internalMap.get(entry.getKey());

            assertNotNull("Missing entry for class " + entry.getKey(), actual);
            assertTrue("Field collection mismatch for class " + entry.getKey(),
                    actual.containsAll(expected) && expected.containsAll(actual));
        }
    }
}
