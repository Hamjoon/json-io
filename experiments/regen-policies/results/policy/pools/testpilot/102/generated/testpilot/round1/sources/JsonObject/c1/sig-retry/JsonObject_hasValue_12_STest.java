package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_12_STest {

    @Test
    public void testHasValue() {
        // 1. Empty JsonObject – should report no value
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject should not have a value", empty.hasValue());

        // 2. JsonObject that only contains a null entry – still should report no value
        JsonObject withNull = new JsonObject();
        withNull.put("nullKey", null);
        assertFalse("JsonObject containing only null should not have a value", withNull.hasValue());

        // 3. JsonObject that wraps a non‑null primitive value – should report having a value
        JsonObject withPrimitive = new JsonObject("someValue");
        assertTrue("JsonObject wrapping a non‑null primitive should have a value", withPrimitive.hasValue());

        // 4. JsonObject that wraps a null primitive – should report no value
        JsonObject withNullPrimitive = new JsonObject(null);
        assertFalse("JsonObject wrapping a null primitive should not have a value", withNullPrimitive.hasValue());
    }
}
