package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> includeNames = Arrays.asList("first", "second");

        // Act
        WriteOptionsBuilder returned = builder.addIncludedFields(Sample.class, includeNames);

        // Assert that the builder returns itself for chaining
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Use reflection to obtain the private map that stores the included fields
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Verify that the map contains an entry for Sample.class
        assertTrue("Map of included fields should contain the Sample class", includedMap.containsKey(Sample.class));

        // Verify that the set of field names matches what we added
        Set<String> storedNames = includedMap.get(Sample.class);
        assertNotNull("Stored field name set should not be null", storedNames);
        assertEquals("Stored field name set should contain exactly the supplied names",
                new HashSet<>(includeNames), storedNames);

        // Add a second call to ensure that fields are merged (not replaced)
        builder.addIncludedFields(Sample.class, Collections.singleton("first"));
        Set<String> mergedNames = includedMap.get(Sample.class);
        assertEquals("After a second call, the set should still contain both names",
                new HashSet<>(Arrays.asList("first", "second")), mergedNames);
    }
}
