package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_38_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String first;
        public int second;
    }

    /**
     * Helper that extracts the internal map that stores the included fields.
     * The actual field name differs between library versions (e.g. {@code includedFields}
     * or {@code includedFieldsMap}), so we try both.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Set<String>> getIncludedFieldsMap(Object target) throws Exception {
        Class<?> clazz = target.getClass();
        try {
            Field f = clazz.getDeclaredField("includedFields");
            f.setAccessible(true);
            return (Map<Class<?>, Set<String>>) f.get(target);
        } catch (NoSuchFieldException ignored) {
            // some versions use a different name
            Field f = clazz.getDeclaredField("includedFieldsMap");
            f.setAccessible(true);
            return (Map<Class<?>, Set<String>>) f.get(target);
        }
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> includeNames = Arrays.asList("first", "second");

        // Act
        WriteOptionsBuilder returned = builder.addIncludedFields(Sample.class, includeNames);

        // Assert that the builder returns itself for chaining
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Retrieve the internal map from the builder (or from the built options if the builder does not keep it)
        Map<Class<?>, Set<String>> includedMap;
        try {
            includedMap = getIncludedFieldsMap(builder);
        } catch (NoSuchFieldException e) {
            // Fallback – the map may be stored inside the immutable WriteOptions object
            WriteOptions options = builder.build();
            includedMap = getIncludedFieldsMap(options);
        }

        // Verify that the map contains an entry for Sample.class
        assertTrue("Map of included fields should contain the Sample class", includedMap.containsKey(Sample.class));

        // Verify that the set of field names matches what we added
        Set<String> storedNames = includedMap.get(Sample.class);
        assertNotNull("Stored field name set should not be null", storedNames);
        assertEquals("Stored field name set should contain exactly the supplied names",
                new HashSet<>(includeNames), storedNames);

        // Add a second call to ensure that fields are merged (not replaced)
        builder.addIncludedFields(Sample.class, Collections.singleton("first"));
        // Re‑obtain the map in case the builder created a new immutable options instance
        try {
            includedMap = getIncludedFieldsMap(builder);
        } catch (NoSuchFieldException ignored) {
            includedMap = getIncludedFieldsMap(builder.build());
        }
        Set<String> mergedNames = includedMap.get(Sample.class);
        assertEquals("After a second call, the set should still contain both names",
                new HashSet<>(Arrays.asList("first", "second")), mergedNames);
    }
}
