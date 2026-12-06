package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_rehashMaps_26_STest {

    @Test
    public void testRehashMaps() throws Exception {
        // Arrange – create a JsonObject and inject key/value arrays via reflection
        JsonObject jsonObject = new JsonObject();

        String[] keys = new String[] { "first", "second", "third" };
        Object[] items = new Object[] { 10, "twenty", null };

        // set the private fields 'keys' and 'items' that rehashMaps expects
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, keys);

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, items);

        // Act – invoke the private rehashMaps method with useMapsLocal = true
        Method rehashMethod = JsonObject.class.getDeclaredMethod(
                "rehashMaps", boolean.class, Object[].class, Object[].class);
        rehashMethod.setAccessible(true);
        rehashMethod.invoke(jsonObject, true, keys, items);

        // Assert – the internal map should be a LinkedHashMap preserving insertion order
        Field mapField = JsonObject.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapField.get(jsonObject);

        assertNotNull("Map should have been created", map);
        assertTrue("Map should be a LinkedHashMap when useMapsLocal is true",
                map instanceof LinkedHashMap);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals("First entry value", 10, map.get("first"));
        assertEquals("Second entry value", "twenty", map.get("second"));
        assertNull("Third entry value should be null", map.get("third"));

        // Act – invoke again with useMapsLocal = false and a different set of data
        String[] newKeys = new String[] { "alpha", "beta" };
        Object[] newItems = new Object[] { "A", 2 };
        rehashMethod.invoke(jsonObject, false, newKeys, newItems);

        // Assert – the map should now be a regular HashMap (not LinkedHashMap) and contain the new data
        @SuppressWarnings("unchecked")
        Map<String, Object> newMap = (Map<String, Object>) mapField.get(jsonObject);
        assertNotNull("Map should still exist after second rehash", newMap);
        assertFalse("Map should not be a LinkedHashMap when useMapsLocal is false",
                newMap instanceof LinkedHashMap);
        assertEquals("Map should contain two entries after second rehash", 2, newMap.size());
        assertEquals("Alpha entry value", "A", newMap.get("alpha"));
        assertEquals("Beta entry value", 2, newMap.get("beta"));
    }
}
