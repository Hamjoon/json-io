package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_12_SBTest {

    @Test
    public void testHasValue() {
        JsonObject obj = new JsonObject();

        // 1. Empty object – should be false
        assertFalse("Empty JsonObject should not have a value", obj.hasValue());

        // 2. Single entry but not the special VALUE key – should be false
        obj.put("someKey", 42);
        assertFalse("JsonObject with a non‑VALUE key should not have a value", obj.hasValue());

        // 3. Single entry with the VALUE key – should be true
        obj.clear();
        obj.put(JsonObject.VALUE, "the only value");
        assertTrue("JsonObject with only the VALUE key should report hasValue()", obj.hasValue());

        // 4. Add another entry – size > 1, should be false again
        obj.put("anotherKey", "extra");
        assertFalse("JsonObject with more than one entry should not have a value", obj.hasValue());
    }
}
