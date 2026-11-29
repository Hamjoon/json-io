package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_equals_16_SBTest {

    /** Helper to set a private field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to get a private field via reflection. */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    @Test
    public void testEquals() throws Exception {
        // Create two JsonObject instances with identical internal state
        JsonObject o1 = new JsonObject();
        JsonObject o2 = new JsonObject();

        // Populate the shallow‑array fields via reflection
        Object[] items = new Object[]{"x", 10};
        String[] keys = new String[]{"k1", "k2"};

        setField(o1, "items", items);
        setField(o2, "items", items.clone());

        setField(o1, "keys", keys);
        setField(o2, "keys", keys.clone());

        // Populate the map portion via reflection
        Map<String, Object> map1 = new LinkedHashMap<>();
        map1.put("k1", "v1");
        map1.put("k2", 2);
        setField(o1, "jsonStore", map1);

        Map<String, Object> map2 = new LinkedHashMap<>();
        map2.putAll(map1);
        setField(o2, "jsonStore", map2);

        // 1. Reflexive: object equals itself
        assertTrue(o1.equals(o1));

        // 2. Symmetric equality with identical content
        assertTrue(o1.equals(o2));
        assertTrue(o2.equals(o1));

        // 3. Different 'items' array -> not equal
        setField(o2, "items", new Object[]{"x", 99});
        assertFalse(o1.equals(o2));
        // restore
        setField(o2, "items", getField(o1, "items"));

        // 4. Different 'keys' array -> not equal
        setField(o2, "keys", new String[]{"k1", "different"});
        assertFalse(o1.equals(o2));
        // restore
        setField(o2, "keys", getField(o1, "keys"));

        // 5. Different map content -> not equal
        map2.put("k2", 999);
        assertFalse(o1.equals(o2));
        // restore
        map2.put("k2", 2);

        // 6. Comparison with an object of another type -> not equal
        assertFalse(o1.equals("not a JsonObject"));
    }
}
