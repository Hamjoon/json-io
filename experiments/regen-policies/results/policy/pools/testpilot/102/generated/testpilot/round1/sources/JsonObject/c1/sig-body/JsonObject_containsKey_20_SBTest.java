package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonObject#containsKey(Object)} method.
 * The test covers both internal code paths:
 *   1. When the {@code keys} array is present.
 *   2. When the {@code keys} array is {@code null} and the call is delegated to {@code jsonStore}.
 */
public class JsonObject_containsKey_20_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // --------------------------------------------------------------------
        // 1. keys array present – should search the array directly.
        // --------------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();               // default ctor
        // inject a keys array ["alpha","beta"]
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, new Object[] { "alpha", "beta" });

        // verify that existing keys are found
        assertTrue("Should contain key \"alpha\" from keys array", jsonObject.containsKey("alpha"));
        assertTrue("Should contain key \"beta\" from keys array", jsonObject.containsKey("beta"));
        // verify that a missing key is not found
        assertFalse("Should not contain key \"gamma\" (not in keys array)", jsonObject.containsKey("gamma"));

        // --------------------------------------------------------------------
        // 2. keys array null – should delegate to jsonStore.
        // --------------------------------------------------------------------
        // clear the keys field so the method falls back to jsonStore
        keysField.set(jsonObject, null);

        // create a backing map and inject it as jsonStore
        Map<String, Object> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, backingMap);

        // verify that keys present in the backing map are reported
        assertTrue("Should contain key \"one\" from jsonStore", jsonObject.containsKey("one"));
        assertTrue("Should contain key \"two\" from jsonStore", jsonObject.containsKey("two"));
        // verify that a missing key is not reported
        assertFalse("Should not contain key \"three\" (not in jsonStore)", jsonObject.containsKey("three"));
    }
}
