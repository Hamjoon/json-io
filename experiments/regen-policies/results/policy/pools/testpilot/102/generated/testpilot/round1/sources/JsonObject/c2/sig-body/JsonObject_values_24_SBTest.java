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
public class JsonObject_values_24_SBTest {

    @Test
    public void testValues() throws Exception {
        // ---------- Scenario 1: items array is present ----------
        JsonObject objWithItems = new JsonObject();

        // Use reflection to set the private 'items' field
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] {"a", "b", "a"}; // duplicate "a" to test set semantics
        itemsField.set(objWithItems, items);

        // Ensure jsonStore is null so the branch is taken
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(objWithItems, null);

        Collection<Object> valuesFromItems = objWithItems.values();

        // The implementation uses a LinkedHashSet, so duplicates are removed and order is preserved.
        assertTrue(valuesFromItems instanceof LinkedHashSet);
        assertThat(valuesFromItems, Matchers.contains("a", "b"));
        assertEquals(2, valuesFromItems.size());

        // ---------- Scenario 2: items is null, jsonStore provides values ----------
        JsonObject objWithStore = new JsonObject();

        // Set items to null explicitly
        itemsField.set(objWithStore, null);

        // Prepare a LinkedHashMap to preserve insertion order
        Map<String, Object> store = new LinkedHashMap<>();
        store.put("first", 1);
        store.put("second", 2);
        store.put("third", 3);
        jsonStoreField.set(objWithStore, store);

        Collection<Object> valuesFromStore = objWithStore.values();

        // The returned collection should be the same as jsonStore.values()
        assertSame(store.values(), valuesFromStore);
        assertThat(valuesFromStore, Matchers.contains(1, 2, 3));
        assertEquals(3, valuesFromStore.size());
    }
}
