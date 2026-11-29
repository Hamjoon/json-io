package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#get(Object)}.
 */
public class JsonObject_get_17_STest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with a variety of keys
        JsonObject json = new JsonObject();
        json.put("stringKey", "stringValue");
        json.put(42, "intKey");
        json.put(null, "nullKey");
        json.put("nullValue", null);

        // Act & Assert: existing keys return the correct values
        assertEquals("stringValue", json.get("stringKey"));
        assertEquals("intKey", json.get(42));
        assertEquals("nullKey", json.get(null));
        assertNull(json.get("nullValue"));

        // Act & Assert: non‑existent keys return null
        assertNull(json.get("missingKey"));
        assertNull(json.get(999));

        // Additional sanity check using Hamcrest matcher
        assertThat(json.get("stringKey"), Matchers.is("stringValue"));
    }
}
