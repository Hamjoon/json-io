package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_12_STest {

    @Test
    public void testHasValue() {
        // JsonObject with no value should report false
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject should not have a value", empty.hasValue());

        // JsonObject constructed with a non‑null primitive/value should report true
        JsonObject withValue = new JsonObject("test string");
        assertTrue("JsonObject constructed with a non‑null value should have a value", withValue.hasValue());

        // JsonObject constructed explicitly with null should still report false
        JsonObject nullValue = new JsonObject(null);
        assertFalse("JsonObject constructed with null should not have a value", nullValue.hasValue());
    }
}
