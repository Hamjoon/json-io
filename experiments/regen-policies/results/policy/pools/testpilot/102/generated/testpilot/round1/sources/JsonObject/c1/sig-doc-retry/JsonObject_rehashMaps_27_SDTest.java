package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_27_SDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // Create a JsonObject instance
        JsonObject jo = new JsonObject();

        // Prepare a backing map that will receive the re‑hashed entries.
        // The original implementation creates the map lazily, so we do not
        // need to inject it via reflection – we only need to verify that it
        // is populated after the call to rehashMaps().
        //
        // Inject the keys array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jo, new String[]{"alpha", "beta"});

        // Inject the items array (parallel to keys)
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jo, new Object[]{42, "value"});

        // Invoke the package‑private rehashMaps() method
        Method rehash = JsonObject.class.getDeclaredMethod("rehashMaps");
        rehash.setAccessible(true);
        rehash.invoke(jo);

        // -----------------------------------------------------------------
        // Verify that a Map field now contains the expected entries.
        // The exact name of the field is not part of the public contract,
        // therefore we locate the first field whose type is assignable from
        // java.util.Map and inspect its contents.
        // -----------------------------------------------------------------
        Map<?, ?> internalMap = null;
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<?, ?> candidate = (Map<?, ?>) f.get(jo);
                if (candidate != null) {
                    internalMap = candidate;
                    break;
                }
            }
        }

        assertNotNull("Internal map should have been created by rehashMaps()", internalMap);
        assertEquals("Map should contain two entries after rehash", 2, internalMap.size());
        assertEquals("First entry value mismatch", 42, internalMap.get("alpha"));
        assertEquals("Second entry value mismatch", "value", internalMap.get("beta"));

        // Verify that the temporary arrays have been cleared (set to null)
        assertNull("keys array should be cleared after rehash", keysField.get(jo));
        assertNull("items array should be cleared after rehash", itemsField.get(jo));
    }
}
