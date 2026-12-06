package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#put(Object, Object)}.
 */
public class JsonObject_put_19_STest {

    @Test
    public void testPut() {
        JsonObject json = new JsonObject();

        // 1. Adding a new entry should return null and store the value.
        Object previous = json.put("firstKey", 123);
        assertNull("Putting a new key should return null", previous);
        assertThat(json.get("firstKey"), Matchers.equalTo(123));
        assertThat(json.size(), Matchers.is(1));

        // 2. Overwriting an existing key should return the old value.
        previous = json.put("firstKey", 456);
        assertThat("Putting an existing key should return the previous value", previous, Matchers.equalTo(123));
        assertThat(json.get("firstKey"), Matchers.equalTo(456));
        assertThat(json.size(), Matchers.is(1)); // size unchanged

        // 3. Null values are allowed and replace the previous mapping.
        previous = json.put("firstKey", null);
        assertThat("Previous value should be the last non‑null value", previous, Matchers.equalTo(456));
        assertTrue("Value should now be null", json.get("firstKey") == null);
        assertThat(json.size(), Matchers.is(1));

        // 4. Non‑String keys are accepted (JsonObject behaves like a Map).
        Object keyObj = new Object();
        previous = json.put(keyObj, "objectValue");
        assertNull("New non‑String key should return null", previous);
        assertThat(json.get(keyObj), Matchers.equalTo("objectValue"));
        assertThat(json.size(), Matchers.is(2));

        // 5. Re‑adding the same non‑String key returns the previous value.
        previous = json.put(keyObj, "newObjectValue");
        assertThat(previous, Matchers.equalTo("objectValue"));
        assertThat(json.get(keyObj), Matchers.equalTo("newObjectValue"));
        assertThat(json.size(), Matchers.is(2));
    }
}
