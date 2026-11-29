package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addExcludedField_38_STest {

    // Simple POJO used for the test
    public static class Sample {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add excluded fields for Sample
        builder.addExcludedField(Sample.class, "a");
        builder.addExcludedField(Sample.class, "b");
        // Adding the same field again should not create duplicates
        builder.addExcludedField(Sample.class, "a");

        // The builder stores excluded fields in a private map.
        // The exact field name may differ between library versions, so we try the known possibilities.
        Field mapField = null;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFieldsByClass");
        } catch (NoSuchFieldException ignored) {
            // fallback to older name
            mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Verify that the map contains an entry for Sample.class
        assertTrue("Excluded map should contain Sample class", excludedMap.containsKey(Sample.class));

        Set<String> excludedSet = excludedMap.get(Sample.class);
        // The set should contain exactly the two distinct field names we added
        assertEquals("Excluded set should contain exactly two field names", 2, excludedSet.size());
        assertTrue("Excluded set should contain field 'a'", excludedSet.contains("a"));
        assertTrue("Excluded set should contain field 'b'", excludedSet.contains("b"));
        // Ensure that a non‑excluded field is not present
        assertFalse("Excluded set should not contain field 'c'", excludedSet.contains("c"));
    }
}
