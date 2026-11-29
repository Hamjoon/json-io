package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_39_SBTest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of classes to field names
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(String.class, Arrays.asList("value", "hash"));
        includeMap.put(Integer.class, Collections.singleton("value"));

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);

        // Build the WriteOptions instance
        WriteOptions writeOptions = builder.build();

        // Use the public accessor (or fallback to reflection) to obtain the included fields map
        Map<Class<?>, Collection<String>> actualIncluded = getIncludedFields(writeOptions);

        // Verify that the map contains the expected entries
        assertNotNull("includedFields map should not be null", actualIncluded);
        assertEquals("Map should contain exactly 2 entries", 2, actualIncluded.size());

        // Verify String.class entry
        Collection<String> stringFields = actualIncluded.get(String.class);
        assertNotNull("String entry should be present", stringFields);
        assertTrue("String fields should contain 'value'", stringFields.contains("value"));
        assertTrue("String fields should contain 'hash'", stringFields.contains("hash"));

        // Verify Integer.class entry
        Collection<String> intFields = actualIncluded.get(Integer.class);
        assertNotNull("Integer entry should be present", intFields);
        assertEquals("Integer should have exactly one field", 1, intFields.size());
        assertTrue("Integer fields should contain 'value'", intFields.contains("value"));
    }

    /**
     * Retrieves the included‑fields map from a {@link WriteOptions} instance.
     * <p>
     * The current version of json‑io exposes this information via a public
     * {@code getIncludedFields()} method.  Older versions stored the data in a
     * private field called {@code includedFields}.  To keep the test robust
     * across versions we first try the accessor method and, if it does not
     * exist, fall back to reflection.
     *
     * @param options the WriteOptions instance produced by the builder
     * @return the map of classes to the collections of field names that were
     *         added via {@code addIncludedFields}
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Collection<String>> getIncludedFields(WriteOptions options) {
        try {
            // Preferred: public accessor (available in recent releases)
            return options.getIncludedFields();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback for older releases – use reflection to read the private field
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("includedFields");
                field.setAccessible(true);
                return (Map<Class<?>, Collection<String>>) field.get(options);
            } catch (Exception ex) {
                throw new AssertionError("Unable to obtain includedFields from WriteOptions", ex);
            }
        }
    }
}
