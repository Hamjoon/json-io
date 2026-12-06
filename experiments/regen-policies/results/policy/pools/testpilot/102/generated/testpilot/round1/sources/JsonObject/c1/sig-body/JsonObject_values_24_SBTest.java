package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@code values()} method of {@link JsonObject}.
 * The method has two distinct code paths:
 * <ul>
 *   <li>If the internal {@code items} array is non‑null, the values are taken from that array.</li>
 *   <li>Otherwise the values are taken from the internal {@code jsonStore} map.</li>
 * </ul>
 * This single test exercises both branches using reflection to set the private fields.
 */
public class JsonObject_values_24_SBTest {

    @Test
    public void testValues() throws Exception {
        // -----------------------------------------------------------------
        // 1. When items array is present, values() should return a collection
        //    containing the array elements (as a LinkedHashSet, preserving order).
        // -----------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();

        // Use reflection to inject a non‑null items array.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] itemsArray = new Object[] { "first", 123, true };
        itemsField.set(jsonObject, itemsArray);

        Collection<Object> valuesFromItems = jsonObject.values();

        // Verify size and exact contents (order is preserved by LinkedHashSet).
        assertEquals("Expected three values from items array", 3, valuesFromItems.size());
        assertThat("Values should match the items array in order",
                valuesFromItems, Matchers.contains("first", 123, true));

        // -----------------------------------------------------------------
        // 2. When items array is null, values() should delegate to jsonStore.values().
        // -----------------------------------------------------------------
        // Clear the items field.
        itemsField.set(jsonObject, null);

        // Prepare a jsonStore map with known entries.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        Map<String, Object> jsonStore = new LinkedHashMap<>();
        jsonStore.put("key1", "valueOne");
        jsonStore.put("key2", 456);
        storeField.set(jsonObject, jsonStore);

        Collection<Object> valuesFromStore = jsonObject.values();

        // Verify size and that the collection contains exactly the map values,
        // order is not guaranteed for the collection returned by Map.values(),
        // so we use containsInAnyOrder.
        assertEquals("Expected two values from jsonStore", 2, valuesFromStore.size());
        assertThat("Values should match the map's values",
                valuesFromStore, Matchers.containsInAnyOrder("valueOne", 456));
    }
}
