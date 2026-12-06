package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#setValue(Object)}.
 */
public class JsonObject_setValue_9_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange – create a JsonObject and obtain the internal key used for the value.
        JsonObject json = new JsonObject();

        // The JsonObject class stores the value under a static field named VALUE.
        Field valueField = JsonObject.class.getDeclaredField("VALUE");
        valueField.setAccessible(true);
        String valueKey = (String) valueField.get(null); // static field, instance is null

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
