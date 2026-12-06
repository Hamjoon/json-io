package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#containsKey(Object)}.
 */
public class JsonObject_containsKey_15_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with known keys
        JsonObject json = new JsonObject();
        json.put("alpha", 1);
        json.put("beta", "two");
        json.put(42, true);          // non‑String key is allowed because JsonObject delegates to a Map
        json.put(null, "nullKey");   // some implementations allow a null key; we test the contract

        // Act & Assert: existing keys should be reported as present
        assertTrue("JsonObject should contain key \"alpha\"", json.containsKey("alpha"));
        assertTrue("JsonObject should contain key \"beta\"", json.containsKey("beta"));
        assertTrue("JsonObject should contain numeric key 42", json.containsKey(42));

        // Act & Assert: a key that was never added must be reported as absent
        assertFalse("JsonObject should not contain key \"gamma\"", json.containsKey("gamma"));
        assertFalse("JsonObject should not contain key 99", json.containsKey(99));

        // Act & Assert: null key handling – depends on underlying map implementation.
        // json-io's JsonObject forwards to a LinkedHashMap which permits null keys,
        // so containsKey(null) should be true after we put a null key.
        assertTrue("JsonObject should contain a null key after insertion", json.containsKey(null));

        // Additionally demonstrate Hamcrest matcher usage (optional but shows flexibility)
        assertThat("containsKey should return true for existing key", json.containsKey("alpha"), Matchers.is(true));
    }
}
