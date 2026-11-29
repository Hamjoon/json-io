package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_11_SBTest {

    @Test
    public void testHasValue() {
        // Empty JsonObject – should be false
        JsonObject empty = new JsonObject();
        assertFalse("Empty object should not have a value", empty.hasValue());

        // Only the VALUE key present – should be true
        JsonObject onlyValue = new JsonObject();
        onlyValue.put("value", "some data");
        assertTrue("Object with only 'value' key should have a value", onlyValue.hasValue());

        // VALUE key plus another key – should be false (size > 1)
        onlyValue.put("extra", 42);
        assertFalse("Object with 'value' and another key should not have a value", onlyValue.hasValue());

        // Single non‑VALUE key – should be false
        JsonObject nonValue = new JsonObject();
        nonValue.put("other", "data");
        assertFalse("Object with a single non‑'value' key should not have a value", nonValue.hasValue());

        // VALUE key present with a null value – still true because the key exists and size == 1
        JsonObject nullValue = new JsonObject();
        nullValue.put("value", null);
        assertTrue("Object with only 'value' key (null value) should have a value", nullValue.hasValue());
    }
}
