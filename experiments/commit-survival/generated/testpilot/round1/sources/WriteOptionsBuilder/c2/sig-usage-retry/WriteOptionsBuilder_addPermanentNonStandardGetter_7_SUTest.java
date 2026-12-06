package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SUTest {

    // Simple POJO used for the test
    public static class MyClass {
        private final String value = "test";

        public String getFoo() {
            return value;
        }
    }

    /**
     * Helper that discovers the private static map used by {@link WriteOptionsBuilder}
     * to store permanent non‑standard getters.  The exact field name may change
     * between library versions, so we locate it by its type and by a name
     * pattern that is unlikely to match any other field.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getPermanentNonStandardGetterMap()
            throws NoSuchFieldException, IllegalAccessException {
        Field target = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // must be a static Map field whose name hints at the purpose
            if (Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("permanent")
                    && f.getName().toLowerCase().contains("getter")) {
                target = f;
                break;
            }
        }
        if (target == null) {
            throw new NoSuchFieldException("Unable to locate permanent non‑standard getter map");
        }
        target.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) target.get(null);
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Invoke the static method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(MyClass.class, "foo", "getFoo");

        // -----------------------------------------------------------------
        // 2. Retrieve the internal map via reflection (field name may vary)
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> permanentMap = getPermanentNonStandardGetterMap();

        // -----------------------------------------------------------------
        // 3. Verify that the map now contains an entry for MyClass with the
        //    expected field‑to‑method mapping.
        // -----------------------------------------------------------------
        assertNotNull("The permanent non‑standard getter map must not be null", permanentMap);
        Map<String, String> classMap = permanentMap.get(MyClass.class);
        assertNotNull("There must be a mapping entry for MyClass", classMap);
        assertEquals("The getter method name for field 'foo' is incorrect",
                "getFoo", classMap.get("foo"));

        // -----------------------------------------------------------------
        // 4. Adding a second getter for the same class should not replace the
        //    existing entry but should add a new one.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(MyClass.class, "bar", "getBar");
        // (We deliberately do not implement getBar on MyClass – the builder
        //  does not validate the method existence at registration time.)

        // Refresh the map reference (the same object is used, but we read it again
        // for clarity).
        Map<Class<?>, Map<String, String>> refreshedMap = getPermanentNonStandardGetterMap();
        Map<String, String> refreshedClassMap = refreshedMap.get(MyClass.class);
        assertNotNull("Mapping for MyClass must still exist after second addition", refreshedClassMap);
        assertEquals("Existing mapping for 'foo' must remain unchanged",
                "getFoo", refreshedClassMap.get("foo"));
        assertEquals("New mapping for 'bar' must be present",
                "getBar", refreshedClassMap.get("bar"));
    }
}
