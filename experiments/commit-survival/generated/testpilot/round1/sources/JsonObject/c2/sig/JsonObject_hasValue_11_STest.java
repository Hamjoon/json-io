package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_11_STest {

    @Test
    public void testHasValue() {
        // Create an empty JsonObject – it should report no value present.
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject should not have a value", empty.hasValue());

        // Add a non‑null entry – now hasValue() must return true.
        empty.put("key1", "value1");
        assertTrue("JsonObject with a non‑null entry should have a value", empty.hasValue());

        // Add a null entry – the presence of the key still counts as a value.
        empty.put("key2", null);
        assertTrue("JsonObject with a null entry should still report having a value", empty.hasValue());

        // Remove all entries – hasValue() should revert to false.
        empty.remove("key1");
        empty.remove("key2");
        assertFalse("JsonObject after removing all entries should not have a value", empty.hasValue());
    }
}
