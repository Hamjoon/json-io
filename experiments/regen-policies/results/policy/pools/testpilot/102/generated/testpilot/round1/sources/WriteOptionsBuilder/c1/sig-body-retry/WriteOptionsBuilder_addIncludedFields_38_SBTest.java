package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_38_SBTest {

    // Simple POJO used for the test
    public static class Sample {
        public int a;
        public String b;
        public double c;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> firstBatch = Arrays.asList("a", "b");
        Collection<String> secondBatch = Collections.singletonList("c");

        // Act – first addition
        WriteOptionsBuilder returned = builder.addIncludedFields(Sample.class, firstBatch);
        // Act – second addition (should merge with the first)
        builder.addIncludedFields(Sample.class, secondBatch);

        // Verify fluent return
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Build the options object to inspect its internal state
        WriteOptions options = builder.build();

        // Use reflection to obtain the private map that stores the included field names.
        // The field name has changed across versions of json‑io, so we try the known
        // possibilities.
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("includedFieldNames");
        } catch (NoSuchFieldException e) {
            // Fallback for older/newer versions where the field is named differently
            mapField = WriteOptions.class.getDeclaredField("includedFields");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains an entry for Sample.class
        assertTrue("Map should contain the Sample class as a key", includedMap.containsKey(Sample.class));

        // Retrieve the set of field names for Sample.class
        Set<String> fieldNames = includedMap.get(Sample.class);

        // Expected set contains all three field names, preserving insertion order (LinkedHashSet)
        List<String> expectedOrder = Arrays.asList("a", "b", "c");
        assertEquals("Field name set should contain exactly the added names",
                new LinkedHashSet<>(expectedOrder), fieldNames);

        // Additionally verify order (LinkedHashSet preserves insertion order)
        assertEquals("Insertion order should be preserved", expectedOrder, new ArrayList<>(fieldNames));
    }
}
