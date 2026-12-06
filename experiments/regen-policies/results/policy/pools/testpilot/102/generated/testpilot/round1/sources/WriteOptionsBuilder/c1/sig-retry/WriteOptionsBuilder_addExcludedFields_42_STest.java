package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;               // <-- added import
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedFields(Map)}.
 */
public class WriteOptionsBuilder_addExcludedFields_42_STest {

    /** Simple class used for the exclusion map. */
    public static class TestClass {
        public String field1;
        public int    field2;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Prepare a map of excluded field names for TestClass
        Map<Class<?>, Collection<String>> excluded = new HashMap<>();
        excluded.put(TestClass.class, Arrays.asList("field1", "field2"));

        // Build WriteOptions with the excluded fields
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedFields(excluded);
        WriteOptions options = builder.build();

        // Use reflection to obtain the private 'excludedFields' map from WriteOptions
        Field excludedField = WriteOptions.class.getDeclaredField("excludedFields");
        excludedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> actual = (Map<Class<?>, Collection<String>>) excludedField.get(options);

        // Verify that the map contains the expected entry and values
        assertNotNull("Excluded fields map should not be null", actual);
        assertTrue("Map should contain TestClass as a key", actual.containsKey(TestClass.class));

        Collection<String> actualNames = actual.get(TestClass.class);
        assertNotNull("Collection of field names for TestClass should not be null", actualNames);
        assertThat("Field names should match the ones supplied",
                actualNames, Matchers.containsInAnyOrder("field1", "field2"));
    }
}
