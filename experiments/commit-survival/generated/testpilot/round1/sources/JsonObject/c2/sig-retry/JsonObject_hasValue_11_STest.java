package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_11_STest {

    @Test
    public void testHasValue() {
        // 1. A freshly‑created JsonObject has no value.
        JsonObject json = new JsonObject();
        assertFalse("New JsonObject should not have a value", json.hasValue());

        // 2. Adding map entries does NOT affect the value flag.
        json.put("key1", "value1");
        json.put("key2", null);
        assertFalse("JsonObject should still report no value after map entries are added", json.hasValue());

        // 3. Setting a non‑null value makes hasValue() true.
        json.setValue("some primitive");
        assertTrue("JsonObject should report having a value after setValue(non‑null) is called", json.hasValue());

        // 4. Setting the value to null clears the value flag.
        json.setValue(null);
        assertFalse("JsonObject should not have a value after setValue(null) is called", json.hasValue());

        // 5. Removing map entries never changes the value flag (still false here).
        json.remove("key1");
        json.remove("key2");
        assertFalse("JsonObject should still not have a value after all map entries are removed", json.hasValue());
    }
}
