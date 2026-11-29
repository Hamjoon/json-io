package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link JsonObject#getItems()}.
 */
public class JsonObject_getItems_5_STest {

    @Test
    public void testGetItems() {
        // 1. Verify that an empty JsonObject returns either null or an empty array.
        JsonObject empty = new JsonObject();
        Object[] emptyItems = empty.getItems();

        // JsonObject may return null for an empty instance – accept both behaviours.
        if (emptyItems != null) {
            assertEquals("Empty JsonObject should return an empty array", 0, emptyItems.length);
        } else {
            // Explicitly assert that null is an acceptable result for an empty JsonObject.
            assertNull("Empty JsonObject may return null", emptyItems);
        }

        // 2. Populate a JsonObject with known entries.
        JsonObject json = new JsonObject();
        json.put("int", 42);
        json.put("str", "hello");

        // 3. Retrieve the items array.
        Object[] items = json.getItems();
        assertNotNull("Items array should not be null when JsonObject has entries", items);
        assertEquals("Items array should contain exactly two entries", 2, items.length);

        // 4. Verify that each element is a Map.Entry and collect keys/values.
        Set<String> keys = new HashSet<>();
        Set<Object> values = new HashSet<>();

        for (Object o : items) {
            assertTrue("Each item should be a Map.Entry", o instanceof Map.Entry);
            @SuppressWarnings("unchecked")
            Map.Entry<Object, Object> entry = (Map.Entry<Object, Object>) o;
            keys.add(String.valueOf(entry.getKey()));
            values.add(entry.getValue());
        }

        // 5. Assert that the expected keys and values are present, regardless of order.
        assertThat("Keys should match those inserted", keys,
                Matchers.containsInAnyOrder("int", "str"));
        assertThat("Values should match those inserted", values,
                Matchers.containsInAnyOrder(42, "hello"));
    }
}
