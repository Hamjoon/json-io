package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link JsonObject#rehashMaps()}.
 *
 * The contract of {@code rehashMaps()} (as defined in json‑io) is to walk the
 * JsonObject graph and replace any nested {@code JsonObject} instances that
 * represent maps with a plain {@code java.util.HashMap}. This ensures that
 * after deserialization the map objects behave like ordinary Java maps.
 *
 * The test creates a JsonObject containing another JsonObject as a value,
 * invokes {@code rehashMaps()}, and then verifies that the nested object has
 * been converted to a {@code HashMap} while the original outer object remains a
 * {@code JsonObject} and all entries are preserved.
 */
public class JsonObject_rehashMaps_29_STest {

    @Test
    public void testRehashMaps() {
        // Arrange: create an outer JsonObject with a nested JsonObject
        JsonObject outer = new JsonObject();
        JsonObject inner = new JsonObject();
        inner.put("innerKey", "innerValue");
        outer.put("nested", inner);
        outer.put("topKey", 42);

        // Pre‑condition checks
        assertTrue("outer should be a JsonObject", outer instanceof JsonObject);
        assertTrue("nested value should initially be a JsonObject", outer.get("nested") instanceof JsonObject);
        assertEquals("inner map should contain the expected entry before rehash", "innerValue",
                ((JsonObject) outer.get("nested")).get("innerKey"));
        assertEquals("top level entry should be present before rehash", 42, outer.get("topKey"));

        // Act: rehash the maps – note that rehashMaps() returns a (potentially new) JsonObject
        JsonObject rehashed = outer.rehashMaps();

        // Assert: outer remains a JsonObject
        assertTrue("outer should still be a JsonObject after rehash", outer instanceof JsonObject);

        // The rehashed object should also be a JsonObject
        assertTrue("rehashed should be a JsonObject", rehashed instanceof JsonObject);

        // The nested map should now be a plain HashMap, not a JsonObject
        Object nestedAfter = rehashed.get("nested");
        assertTrue("nested value should be a HashMap after rehash", nestedAfter instanceof HashMap);
        @SuppressWarnings("unchecked")
        Map<String, Object> nestedMap = (Map<String, Object>) nestedAfter;

        // Verify that the contents of the nested map are unchanged
        assertEquals("innerKey should still map to innerValue after rehash", "innerValue", nestedMap.get("innerKey"));

        // Verify that other entries are untouched
        assertEquals("topKey should still map to 42 after rehash", 42, rehashed.get("topKey"));
    }
}
