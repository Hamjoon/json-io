package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_9_SBTest {

    @Test
    public void testSetValue() {
        // Arrange – create a JsonObject. The JsonObject class stores the value under the key "value".
        JsonObject json = new JsonObject();
        String valueKey = "value";

        // Act – set a non‑null value.
        String first = "first value";
        json.setValue(first);

        // Assert – the map contains the key and the correct value.
        assertTrue("JsonObject should contain the value key after setValue", json.containsKey(valueKey));
        assertEquals("The stored value should match the first value set", first, json.get(valueKey));

        // Act – set a second value (overwrite) and also test null handling.
        String second = "second value";
        json.setValue(second);
        assertEquals("The stored value should be overwritten with the second value", second, json.get(valueKey));

        json.setValue(null);
        assertNull("Setting null should store a null value under the value key", json.get(valueKey));
    }
}
