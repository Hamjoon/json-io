package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class JsonObject_get_22_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with various key/value types
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put(1, "one");
        json.put(null, "nullKey");

        JsonObject nested = new JsonObject();
        nested.put("inner", "value");
        json.put("nested", nested);

        // Act & Assert: verify that get returns the expected values for existing keys
        assertEquals("Alice", json.get("name"));
        assertEquals("one", json.get(1));
        assertEquals("nullKey", json.get(null));

        // Verify that a nested JsonObject is returned unchanged
        Object nestedResult = json.get("nested");
        assertSame(nested, nestedResult);
        assertEquals("value", ((JsonObject) nestedResult).get("inner"));

        // Verify that a missing key returns null
        assertNull(json.get("missing"));

        // Additional sanity check using Hamcrest matcher
        assertThat(json.keySet(), Matchers.containsInAnyOrder("name", 1, null, "nested"));
    }
}
