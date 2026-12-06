package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonObject#rehashMaps(boolean, Object[], Object[])} method.
 * The test covers both execution paths:
 * <ul>
 *   <li>useMapsLocal = true – the method should move the internally stored
 *       {@code KEYS}/{@code ITEMS} arrays back into the JsonObject itself.</li>
 *   <li>useMapsLocal = false – the method should populate the private {@code target}
 *       map supplied to the JsonObject.</li>
 * </ul>
 */
public class JsonObject_rehashMaps_26_SBTest {

    @Test
    public void testRehashMaps() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a JsonObject instance and obtain the private static field names
        // --------------------------------------------------------------------
        JsonObject jo = new JsonObject();

        Field keysField = JsonObject.class.getDeclaredField("KEYS");
        keysField.setAccessible(true);
        String KEYS = (String) keysField.get(null);

        Field itemsField = JsonObject.class.getDeclaredField("ITEMS");
        itemsField.setAccessible(true);
        String ITEMS = (String) itemsField.get(null);

        // Sample key/value arrays used for both branches
        Object[] ks = new Object[]{"alpha", "beta"};
        Object[] vs = new Object[]{10, 20};

        // --------------------------------------------------------------------
        // 1) useMapsLocal == true
        //    The JsonObject should read the internal arrays and populate itself.
        // --------------------------------------------------------------------
        jo.put(KEYS, ks);
        jo.put(ITEMS, vs);

        // invoke the method under test
        jo.rehashMaps(true, null, null);

        // The internal storage entries must be removed
        assertFalse("JsonObject should no longer contain internal KEYS entry", jo.containsKey(KEYS));
        assertFalse("JsonObject should no longer contain internal ITEMS entry", jo.containsKey(ITEMS));

        // The map must now contain the transferred entries
        assertEquals("Map size after rehashMaps(true)", 2, jo.size());
        assertEquals(10, jo.get("alpha"));
        assertEquals(20, jo.get("beta"));

        // --------------------------------------------------------------------
        // 2) useMapsLocal == false
        //    The method should populate the private 'target' map supplied to the JsonObject.
        // --------------------------------------------------------------------
        JsonObject jo2 = new JsonObject();

        // Inject a fresh target map via reflection
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Map<Object, Object> target = new HashMap<>();
        targetField.set(jo2, target);

        // invoke the method under test with the external arrays
        jo2.rehashMaps(false, ks, vs);

        // Verify that the external map received the entries
        assertEquals("Target map size after rehashMaps(false)", 2, target.size());
        assertEquals(10, target.get("alpha"));
        assertEquals(20, target.get("beta"));
    }
}
