package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_hasValue_12_SBTest {

    @Test
    public void testHasValue() {
        JsonObject json = new JsonObject();

        // Case 1: exactly one entry with key "value" -> should be true
        json.put("value", "some data");
        assertTrue("hasValue() should return true when only 'value' key is present", json.hasValue());

        // Case 2: exactly one entry but key is not "value" -> should be false
        json.clear();
        json.put("otherKey", 123);
        assertFalse("hasValue() should return false when single entry key is not 'value'", json.hasValue());

        // Case 3: more than one entry, even if "value" is present -> should be false
        json.clear();
        json.put("value", "first");
        json.put("extra", "second");
        assertFalse("hasValue() should return false when more than one entry exists", json.hasValue());
    }
}
