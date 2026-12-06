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

        // After adding a key/value pair, hasValue() should return true
        JsonObject withValue = new JsonObject();
        withValue.put("testKey", "testValue");
        assertTrue("JsonObject with a key/value should have a value", withValue.hasValue());
    }
}
