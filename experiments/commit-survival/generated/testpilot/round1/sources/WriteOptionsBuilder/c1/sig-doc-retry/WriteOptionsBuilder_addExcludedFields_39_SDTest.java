package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_39_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String a;
        public int b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a collection of field names to exclude
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly via its public constructor.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> toExclude = Arrays.asList("a", "nonExistingField");

        // Act – add the excluded fields for Sample.class
        builder.addExcludedFields(Sample.class, toExclude);

        // Use reflection to obtain the internal map that stores excluded fields.
        // The field is named "excludedFields" in the current implementation,
        // but we also fall back to any Map‑typed field if the name changes.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                if ("excludedFields".equals(f.getName())) {
                    mapField = f;
                    break;
                }
                // keep a candidate if we haven't found the exact name yet
                if (mapField == null) {
                    mapField = f;
                }
            }
        }
        assertNotNull("Could not locate the internal excluded‑fields map", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Assert – the map contains an entry for Sample.class
        assertTrue("Map should contain an entry for Sample.class", excludedMap.containsKey(Sample.class));

        // The stored set must contain exactly the fields we passed (order not important)
        Set<String> stored = excludedMap.get(Sample.class);
        assertEquals("Stored excluded fields size mismatch", new HashSet<>(toExclude), stored);
    }
}
