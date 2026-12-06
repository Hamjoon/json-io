package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_14_STest {

    @Test
    public void testHasValue() {
        // An empty JsonObject should report no value
        JsonObject empty = new JsonObject();
        assertFalse("Empty JsonObject should not have a value", empty.hasValue());

        // JsonObject reports a value only when its internal 'value' field is set,
        // not when a key/value pair is added to the map representation.
        JsonObject withValue = new JsonObject();
        withValue.setValue("testValue");   // set the internal primitive value
        assertTrue("JsonObject with a primitive value should have a value", withValue.hasValue());

        // Adding a regular key/value pair does NOT affect hasValue()
        JsonObject mapOnly = new JsonObject();
        mapOnly.put("testKey", "testValue");
        assertFalse("JsonObject with only map entries should not have a primitive value", mapOnly.hasValue());
    }
}
