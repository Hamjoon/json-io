package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class JsonObject_equals_16_SBTest {

    @Test
    public void testEquals() {
        // Create two JsonObject instances with identical internal state
        JsonObject o1 = new JsonObject();
        JsonObject o2 = new JsonObject();

        // Populate the shallow‑array fields
        o1.items = new Object[]{"x", 10};
        o2.items = new Object[]{"x", 10};

        o1.keys = new String[]{"k1", "k2"};
        o2.keys = new String[]{"k1", "k2"};

        // Populate the map portion
        o1.jsonStore = new LinkedHashMap<>();
        o2.jsonStore = new LinkedHashMap<>();
        o1.jsonStore.put("k1", "v1");
        o1.jsonStore.put("k2", 2);
        o2.jsonStore.putAll(o1.jsonStore);

        // 1. Reflexive: object equals itself
        assertTrue(o1.equals(o1));

        // 2. Symmetric equality with identical content
        assertTrue(o1.equals(o2));
        assertTrue(o2.equals(o1));

        // 3. Different 'items' array -> not equal
        o2.items = new Object[]{"x", 99};
        assertFalse(o1.equals(o2));
        // restore
        o2.items = o1.items;

        // 4. Different 'keys' array -> not equal
        o2.keys = new String[]{"k1", "different"};
        assertFalse(o1.equals(o2));
        // restore
        o2.keys = o1.keys;

        // 5. Different map content -> not equal
        o2.jsonStore.put("k2", 999);
        assertFalse(o1.equals(o2));
        // restore
        o2.jsonStore.put("k2", 2);

        // 6. Comparison with an object of another type -> not equal
        assertFalse(o1.equals("not a JsonObject"));
    }
}
