package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_22_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with diverse key types
        JsonObject json = new JsonObject();
        json.put("stringKey", 123);
        json.put(42, "integerKey");
        json.put(true, false); // boolean key

        // Act & Assert: verify that existing keys are reported correctly
        assertTrue("Should contain key \"stringKey\"", json.containsKey("stringKey"));
        assertTrue("Should contain key 42", json.containsKey(42));
        assertTrue("Should contain key true", json.containsKey(true));

        // Act & Assert: verify that non‑existent keys are reported as absent
        assertFalse("Should not contain missing key \"absent\"", json.containsKey("absent"));
        assertFalse("Should not contain missing key 99", json.containsKey(99));
        assertFalse("Should not contain missing key false", json.containsKey(false));

        // Act & Assert: verify behavior with a null key (JsonObject follows Map contract – returns false)
        assertFalse("Should not contain null key", json.containsKey(null));

        // Act: remove a key and verify that containsKey reflects the change
        json.remove(42);
        assertFalse("After removal, should not contain key 42", json.containsKey(42));
    }
}
