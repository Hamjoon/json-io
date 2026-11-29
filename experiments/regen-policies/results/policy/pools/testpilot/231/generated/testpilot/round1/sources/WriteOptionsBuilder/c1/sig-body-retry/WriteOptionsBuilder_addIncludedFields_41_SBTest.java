package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_SBTest {

    // Simple POJO used for the test
    public static class SampleClass {
        public int field1;
        private String field2;
    }

    /**
     * Helper that returns the internal map used by {@link WriteOptionsBuilder} to store the
     * included field names.  The exact field name differs between versions of json‑io
     * (e.g. {@code includedFieldNames} or {@code includedFields}).  This method attempts
     * to locate the appropriate field via reflection, falling back to the first field of
     * type {@code Map<Class<?>, Collection<String>>} if the known names are not present.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Collection<String>> getInternalIncludedMap(WriteOptionsBuilder builder)
            throws Exception {
        Class<?> clazz = WriteOptionsBuilder.class;
        List<String> possibleNames = Arrays.asList("includedFieldNames", "includedFields", "includedFieldMap");

        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return (Map<Class<?>, Collection<String>>) f.get(builder);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        // If none of the known names exist, search for any Map<Class<?>, Collection<String>> field
        for (Field f : clazz.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof Map) {
                    // Perform a shallow type‑check on the generic contents
                    Map<?, ?> map = (Map<?, ?>) value;
                    if (!map.isEmpty()) {
                        Object firstKey = map.keySet().iterator().next();
                        Object firstVal = map.values().iterator().next();
                        if (firstKey instanceof Class && firstVal instanceof Collection) {
                            return (Map<Class<?>, Collection<String>>) map;
                        }
                    } else {
                        // Empty map is also acceptable – we assume it is the right one
                        return (Map<Class<?>, Collection<String>>) map;
                    }
                }
            }
        }

        throw new NoSuchFieldException("Unable to locate the internal included‑fields map in WriteOptionsBuilder");
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Prepare the map that will be passed to addIncludedFields
        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(SampleClass.class, Arrays.asList("field1", "field2"));

        // Create a fresh builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(input);

        // Retrieve the internal map via reflection (robust to field‑name changes)
        Map<Class<?>, Collection<String>> internalMap = getInternalIncludedMap(builder);

        // Verify that the internal map now contains the entry we added
        assertNotNull("Internal included‑fields map should not be null", internalMap);
        assertTrue("Internal map should contain SampleClass key", internalMap.containsKey(SampleClass.class));

        Collection<String> storedFields = internalMap.get(SampleClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        // The builder may store the fields in a Set, so we just check for presence of both names
        assertTrue("Stored fields should contain 'field1'", storedFields.contains("field1"));
        assertTrue("Stored fields should contain 'field2'", storedFields.contains("field2"));
        // Ensure no extra fields were added
        assertEquals("Exactly two fields should be stored", 2, storedFields.size());
    }
}
