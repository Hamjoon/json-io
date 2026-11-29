package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SDTest {

    // Simple class used for the test – it has a non‑standard setter named "setValueCustom"
    public static class TestClass {
        private String value;

        // non‑standard setter (does not follow the usual "setValue" naming)
        public void setValueCustom(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Helper that returns the static map that stores the permanent non‑standard setter
     * registrations.  In the current JSON‑IO implementation the map lives in the
     * {@link ReadOptions} class, but older versions kept it in {@link ReadOptionsBuilder}.
     * This method tries both locations so the test works against any supported version.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getPermanentMap() throws Exception {
        // First try the field in ReadOptions (the location used by the released library)
        try {
            Field f = ReadOptions.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
            f.setAccessible(true);
            return (Map<Class<?>, Map<String, String>>) f.get(null);
        } catch (NoSuchFieldException ignored) {
            // Fall back to the older location in ReadOptionsBuilder
            Field f = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
            f.setAccessible(true);
            return (Map<Class<?>, Map<String, String>>) f.get(null);
        }
    }

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Obtain the internal map that holds the permanent non‑standard setter registrations
        Map<Class<?>, Map<String, String>> permanentMap = getPermanentMap();

        // Ensure the map does not already contain an entry for TestClass
        assertFalse("Map should not contain TestClass before the call",
                permanentMap.containsKey(TestClass.class));

        // Add a non‑standard setter mapping for TestClass
        ReadOptionsBuilder.addPermanentNonStandardSetter(TestClass.class, "value", "setValueCustom");

        // Verify that the mapping was stored correctly
        assertTrue("Map should now contain TestClass after the call",
                permanentMap.containsKey(TestClass.class));
        Map<String, String> fieldMap = permanentMap.get(TestClass.class);
        assertNotNull("Inner field map must not be null", fieldMap);
        assertEquals("Alias for field 'value' must be 'setValueCustom'",
                "setValueCustom", fieldMap.get("value"));

        // Adding a second alias for the same field should overwrite the previous one
        ReadOptionsBuilder.addPermanentNonStandardSetter(TestClass.class, "value", "setValueAlt");
        assertEquals("Alias should be overwritten with the new method name",
                "setValueAlt", permanentMap.get(TestClass.class).get("value"));
    }
}
