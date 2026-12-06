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

public class JsonObject_values_26_SBTest {

    @Test
    public void testValues() throws Exception {
        // Create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // -----------------------------------------------------------------
        // Scenario 1: items array is non‑null – values() should return a
        // LinkedHashSet containing the distinct items in insertion order.
        // -----------------------------------------------------------------
        Object[] itemsArray = new Object[]{"alpha", "beta", "alpha"}; // duplicate "alpha"
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, itemsArray);

        Collection<Object> valuesFromItems = jsonObject.values();

        // Expect a LinkedHashSet with "alpha" and "beta" (duplicates removed)
        assertThat(valuesFromItems, Matchers.instanceOf(LinkedHashSet.class));
        assertThat(valuesFromItems, Matchers.contains("alpha", "beta"));

        // -----------------------------------------------------------------
        // Scenario 2: items array is null – values() should delegate to
        // jsonStore.values().
        // -----------------------------------------------------------------
        // Set items to null
        itemsField.set(jsonObject, null);

        // Prepare a jsonStore map with known ordering
        LinkedHashMap<String, Object> storeMap = new LinkedHashMap<>();
        storeMap.put("first", 1);
        storeMap.put("second", 2);
        storeMap.put("third", 3);

        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, storeMap);

        Collection<Object> valuesFromStore = jsonObject.values();

        // The collection should reflect the map's values in insertion order
        assertThat(valuesFromStore, Matchers.contains(1, 2, 3));
    }
}
