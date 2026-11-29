package com.cedarsoftware.io;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedFields(Map)}.
 *
 * The test verifies that only the fields explicitly added via {@code addIncludedFields}
 * are serialized. It avoids accessing internal implementation details (such as private
 * fields) and instead checks the observable JSON output.
 */
public class WriteOptionsBuilder_addIncludedFields_39_SBDTest {

    /** Simple dummy class used for testing field inclusion. */
    private static class Dummy {
        public String field1 = "value1";
        public int    field2 = 42;
        public String field3 = "shouldBeExcluded";
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange: create a builder and a map of fields to include (field1 and field2 only)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Dummy.class, Arrays.asList("field1", "field2"));
        builder.addIncludedFields(includeMap);

        // Build the WriteOptions instance that will be used by JsonWriter
        WriteOptions options = builder.build();

        // Act: serialize a Dummy instance using the configured options
        Dummy dummy = new Dummy();
        String json = JsonWriter.objectToJson(dummy, options);

        // Convert the JSON back to a Map for easy inspection
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) JsonReader.jsonToJava(json, Object.class);

        // Assert: only the included fields appear in the JSON output
        assertNotNull("Resulting map must not be null", result);
        assertThat("Result should contain exactly the two included fields",
                result.keySet(), containsInAnyOrder("field1", "field2"));
        assertEquals("value1", result.get("field1"));
        assertEquals(42, ((Number) result.get("field2")).intValue());

        // Ensure the excluded field is really omitted
        assertFalse("field3 should not be present in the serialized output", result.containsKey("field3"));
    }
}
