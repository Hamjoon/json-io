package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests the {@code hashCode()} implementation of {@link JsonObject}.
 * The test verifies that the hash code for a non‑array / non‑collection JsonObject
 * is derived from the underlying map (jsonStore) and that the value is cached
 * (subsequent calls return the same result).
 */
public class JsonObject_hashCode_13_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject json = new JsonObject();
        json.put("name", "Cedar");
        json.put("year", 2023);
        json.put("active", Boolean.TRUE);

        // Expected hash code is the hash code of an equivalent HashMap.
        HashMap<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("name", "Cedar");
        expectedMap.put("year", 2023);
        expectedMap.put("active", Boolean.TRUE);
        int expectedHash = expectedMap.hashCode();

        // Act: obtain the hash code from JsonObject.
        int firstHash = json.hashCode();

        // Assert: the hash code matches the expected map hash code.
        assertEquals("JsonObject hashCode should match underlying map hashCode", expectedHash, firstHash);

        // Act again to verify caching (the value should be identical on subsequent calls).
        int secondHash = json.hashCode();

        // Assert: the cached value is returned unchanged.
        assertEquals("JsonObject hashCode should be cached and return the same value", firstHash, secondHash);
    }
}
