package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_12_STest {

    @Test
    public void testHasValue() {
        // Empty JsonObject – should report no value
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject should not have a value", empty.hasValue());

        // JsonObject with a null entry – still should report no value
        JsonObject withNull = new JsonObject();
        withNull.put("nullKey", null);
        assertFalse("JsonObject containing only null should not have a value", withNull.hasValue());

        // JsonObject with a non‑null entry – should report having a value
        JsonObject withValue = new JsonObject();
        withValue.put("someKey", "someValue");
        assertTrue("JsonObject containing a non‑null value should have a value", withValue.hasValue());

        // Removing the non‑null entry should revert to no value
        withValue.remove("someKey");
        assertFalse("After removing the entry, JsonObject should not have a value", withValue.hasValue());
    }
}
