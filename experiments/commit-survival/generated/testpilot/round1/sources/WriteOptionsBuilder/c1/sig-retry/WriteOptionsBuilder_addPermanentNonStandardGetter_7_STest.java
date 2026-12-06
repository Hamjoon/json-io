package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_STest {

    // Simple dummy class used only for the purpose of this test
    private static class DummyClass {
        private int value;

        public int getValue() {
            return value;
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // Locate the internal map that stores permanent non‑standard getters.
        // The exact field name may vary between library versions, so we
        // search for any static Map field whose name contains
        // "NON_STANDARD_GETTERS".
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getName().toUpperCase().contains("NON_STANDARD_GETTERS")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent non‑standard getters map field", mapField);
        mapField.setAccessible(true);

        // The map is of type Map<Class<?>, Map<String, String>>
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // -----------------------------------------------------------------
        // Defensive clean‑up: ensure no stale entry for DummyClass exists.
        // -----------------------------------------------------------------
        permanentMap.remove(DummyClass.class);

        // -----------------------------------------------------------------
        // Act – register a non‑standard getter for DummyClass.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(DummyClass.class, "value", "getValue");

        // -----------------------------------------------------------------
        // Assert – the internal map now contains the expected entry.
        // -----------------------------------------------------------------
        Map<String, String> inner = permanentMap.get(DummyClass.class);
        assertNotNull("Inner map for DummyClass should have been created", inner);
        assertTrue("Inner map should contain the field name 'value'", inner.containsKey("value"));
        assertEquals("Method name should be recorded as 'getValue'",
                "getValue", inner.get("value"));

        // -----------------------------------------------------------------
        // Clean‑up – remove the test entry so it does not affect other tests.
        // -----------------------------------------------------------------
        permanentMap.remove(DummyClass.class);
    }
}
