package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit test for {@link MapResolver#assignField(JsonObject, Injector, Object)}.
 *
 * The test creates a {@link JsonObject} that represents a single map entry
 * (with the keys {@code "key"} and {@code "value"}), invokes {@code assignField}
 * on a fresh {@link MapResolver} instance and verifies that the supplied map
 * (the {@code rhs} argument) receives the expected entry.
 *
 * The {@link Injector} is not required for this particular code path, so a
 * {@code null} reference is passed.  If the implementation ever requires a
 * non‑null injector, the test can be updated to provide a mock without
 * affecting the core verification logic.
 */
public class MapResolver_assignField_5_SBTest {

    @Test
    public void testAssignField() {
        // Arrange: create a JsonObject that mimics a map entry.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("key", "testKey");
        jsonObj.put("value", "testValue");

        // The map that will receive the entry.
        Map<String, String> targetMap = new HashMap<>();

        // The MapResolver under test. The constructor requires three arguments;
        // passing {@code null} for each is sufficient for this test because the
        // code path exercised does not use them.
        MapResolver resolver = new MapResolver(null, null, null);

        // Act: assign the field using a null injector (not needed for this path).
        resolver.assignField(jsonObj, (Injector) null, targetMap);

        // Assert: the map now contains the expected key/value pair.
        assertEquals("Map should contain exactly one entry", 1, targetMap.size());
        assertTrue("Map should contain the key 'testKey'", targetMap.containsKey("testKey"));
        assertEquals("Value associated with 'testKey' should be 'testValue'",
                     "testValue", targetMap.get("testKey"));
    }
}
