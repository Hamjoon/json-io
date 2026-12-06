package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_40_SBTest {

    // Simple POJO used only as a class token for the test
    public static class Sample {
        public int id;
        private String name;
    }

    /**
     * Helper that locates the internal map that stores the included field names.
     * The exact field name differs between library versions (e.g. {@code includedFieldNames}
     * or {@code includedFields}).  This method searches for a {@code Map} field whose
     * name contains the word “included”.  If none is found the test fails with a clear
     * message.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getIncludedFieldMap(WriteOptions options) throws Exception {
        Field target = null;
        for (Field f : WriteOptions.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("included")) {
                target = f;
                break;
            }
        }
        assertNotNull("WriteOptions does not contain a field that stores included field names", target);
        target.setAccessible(true);
        return (Map<Class<?>, Set<String>>) target.get(options);
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a builder and a collection of field names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("id", "name");

        // Act – add the first batch of fields and then build the options
        builder.addIncludedFields(Sample.class, firstBatch);
        WriteOptions options = builder.build();

        // Use reflection (via helper) to obtain the internal map that stores the included fields
        Map<Class<?>, Set<String>> includedMap = getIncludedFieldMap(options);

        // Assert – the map contains the Sample class and the expected field names
        assertNotNull("includedFieldNames map should not be null", includedMap);
        assertTrue("Map should contain the Sample class as a key", includedMap.containsKey(Sample.class));

        Set<String> storedNames = includedMap.get(Sample.class);
        assertNotNull("Stored field name set should not be null", storedNames);
        assertEquals("Stored field name set should contain exactly the two names added",
                new HashSet<>(firstBatch), storedNames);

        // Add a second batch of fields to verify that the method merges rather than replaces
        Collection<String> secondBatch = Collections.singletonList("extra");
        builder.addIncludedFields(Sample.class, secondBatch);
        WriteOptions optionsAfterSecondAdd = builder.build();

        // Re‑obtain the map from the new options instance
        Map<Class<?>, Set<String>> includedMap2 = getIncludedFieldMap(optionsAfterSecondAdd);

        Set<String> combinedNames = includedMap2.get(Sample.class);
        Set<String> expectedCombined = new HashSet<>(firstBatch);
        expectedCombined.addAll(secondBatch);

        assertEquals("After a second call the field names should be merged",
                expectedCombined, combinedNames);
    }
}
