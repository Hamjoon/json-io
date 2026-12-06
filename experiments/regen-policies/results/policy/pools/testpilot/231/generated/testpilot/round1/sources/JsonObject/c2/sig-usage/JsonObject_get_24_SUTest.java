package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonObject_get_24_SUTest {

    @Test
    public void testGet() {
        // Create a JsonObject and populate it with various key/value pairs
        JsonObject root = new JsonObject();
        root.put("name", "Alice");
        root.put(1, "one");                     // non‑String key
        root.put(null, "nullKey");              // null key (allowed by JsonObject)

        // Nested JsonObject
        JsonObject address = new JsonObject();
        address.put("city", "Paris");
        address.put("zip", 75001);
        root.put("address", address);

        // 1. Simple retrieval by String key
        assertEquals("Alice", root.get("name"));

        // 2. Retrieval by non‑String key
        assertEquals("one", root.get(1));

        // 3. Retrieval of a null key (should return the associated value)
        assertEquals("nullKey", root.get(null));

        // 4. Retrieval of a missing key returns null
        assertNull(root.get("missing"));

        // 5. Retrieval of a nested JsonObject
        Object addressObj = root.get("address");
        assertTrue(addressObj instanceof JsonObject);
        JsonObject retrievedAddress = (JsonObject) addressObj;
        assertThat(retrievedAddress.get("city"), Matchers.is("Paris"));
        assertThat(retrievedAddress.get("zip"), Matchers.is(75001));

        // 6. Ensure that modifications to the nested object are reflected in the parent
        retrievedAddress.put("city", "Lyon");
        assertEquals("Lyon", ((JsonObject) root.get("address")).get("city"));
    }
}
