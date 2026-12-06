package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SDTest {

    // Simple dummy class with a non‑standard getter method.
    public static class Dummy {
        private final int value = 42;

        // Not a standard JavaBean getter (no "getValue" name).
        public int customGet() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Ensure the internal map that stores permanent non‑standard getters is empty before the call.
        clearInternalMaps();

        // Call the method under test.
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "value", "customGet");

        // Verify that the internal map now contains an entry for Dummy.class → ("value" → "customGet").
        boolean found = false;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (!Map.class.isAssignableFrom(f.getType())) {
                continue;
            }
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) f.get(null);
            if (map != null && map.containsKey(Dummy.class)) {
                Object inner = map.get(Dummy.class);
                // The inner object is expected to be another Map<String,String> (field → method name)
                if (inner instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, String> innerMap = (Map<String, String>) inner;
                    if ("customGet".equals(innerMap.get("value"))) {
                        found = true;
                        break;
                    }
                }
            }
        }
        assertTrue("Permanent non‑standard getter should be registered in WriteOptionsBuilder", found);
    }

    /**
     * Helper that clears any existing permanent non‑standard getter registrations.
     * This makes the test independent of the order in which tests are run.
     */
    private void clearInternalMaps() throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (!Map.class.isAssignableFrom(f.getType())) {
                continue;
            }
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) f.get(null);
            if (map != null) {
                map.clear();
            }
        }
    }
}
