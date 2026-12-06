package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SUTest {

    // Simple dummy class used only for the test
    private static class Dummy {
        public String getFoo() { return "foo"; }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Locate the private static map that stores the permanent getters.
        //    In json‑io the field is called PERMANENT_NON_STANDARD_GETTERS.
        //    We look for a static field of type Map whose name matches that
        //    exact constant. If the name ever changes we fall back to the first
        //    static Map field we can find (to keep the test robust).
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                if ("PERMANENT_NON_STANDARD_GETTERS".equals(f.getName())) {
                    mapField = f;
                    break;
                }
                // keep a candidate in case the exact name is not present
                if (mapField == null) {
                    mapField = f;
                }
            }
        }
        assertNotNull("Could not locate the permanent non‑standard getter map", mapField);
        mapField.setAccessible(true);

        // -----------------------------------------------------------------
        // 2. Reset the map to a clean state to avoid interference from other
        //    tests that might have run in the same JVM.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);
        permanentMap.clear();

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "myField", "getFoo");

        // -----------------------------------------------------------------
        // 4. Verify that the map now contains the expected entry.
        // -----------------------------------------------------------------
        assertTrue("Map should contain an entry for Dummy.class", permanentMap.containsKey(Dummy.class));
        Map<String, String> inner = permanentMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy.class must not be null", inner);
        assertEquals("Getter name should be stored under the supplied field name",
                "getFoo", inner.get("myField"));
    }
}
