package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_11_STest {

    @Test
    public void testHasValue() {
        // An empty JsonObject should report no values
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject should have no values", empty.hasValue());

        // Adding a non‑null JsonObject entry should make hasValue() return true
        JsonObject nested = new JsonObject();
        empty.put("firstKey", nested);
        assertTrue("JsonObject with a non‑null JsonObject entry should have a value", empty.hasValue());

        // Adding a null entry should still be considered a value (the map now contains a key)
        empty.put("nullKey", null);
        assertTrue("JsonObject with a null entry should still report having a value", empty.hasValue());

        // Adding a primitive (e.g., String) does NOT count as a value for hasValue()
        empty.clear();
        empty.put("primitiveKey", "primitiveValue");
        assertFalse("JsonObject with only primitive values should not report having a value", empty.hasValue());

        // Removing all entries should revert hasValue() to false
        empty.clear();
        assertFalse("JsonObject after clearing should have no values", empty.hasValue());
    }
}
