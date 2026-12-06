package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * Tests for {@link JsonObject#values()}.
 */
public class JsonObject_values_26_SBTest {

    @Test
    public void testValues() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: JsonObject has a non‑null items array.
        // -----------------------------------------------------------------
        JsonObject obj = new JsonObject();

        // Use reflection to set the private 'items' field.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { "alpha", "beta", "alpha" }; // duplicate "alpha"
        itemsField.set(obj, items);

        // Call values() – should return a LinkedHashSet with duplicates removed,
        // preserving insertion order.
        Collection<Object> valuesFromItems = obj.values();
        assertTrue("Result should be a LinkedHashSet", valuesFromItems instanceof LinkedHashSet);
        // Expected order: "alpha", "beta"
        assertThat(valuesFromItems, Matchers.contains("alpha", "beta"));

        // -----------------------------------------------------------------
        // Scenario 2: items is null, JsonObject falls back to jsonStore.
        // -----------------------------------------------------------------
        // Set items to null.
        itemsField.set(obj, null);

        // Prepare a jsonStore map with known ordering.
        Map<String, Object> store = new LinkedHashMap<>();
        store.put("first", 1);
        store.put("second", 2);
        store.put("third", 3);

        // Use reflection to set the private 'jsonStore' field.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj, store);

        // Call values() – should now delegate to jsonStore.values().
        Collection<Object> valuesFromStore = obj.values();
        // The collection returned by LinkedHashMap.values() preserves insertion order.
        assertThat(valuesFromStore, Matchers.contains(1, 2, 3));
        // Also verify that the collection is the same instance as jsonStore.values().
        assertSame("Should return the jsonStore's values collection", store.values(), valuesFromStore);
    }
}
