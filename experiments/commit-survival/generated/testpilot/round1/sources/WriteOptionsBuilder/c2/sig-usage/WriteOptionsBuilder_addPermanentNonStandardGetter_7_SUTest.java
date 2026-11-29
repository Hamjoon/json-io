package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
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

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Invoke the static method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(MyClass.class, "foo", "getFoo");

        // -----------------------------------------------------------------
        // 2. Reach into WriteOptionsBuilder's private static map that stores
        //    the permanent non‑standard getters.  The field name in the current
        //    version of the library is "permanentNonStandardGetters".  If the
        //    implementation changes, the test will fail – which is exactly
        //    what we want because the contract of the public API has been
        //    broken.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentNonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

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
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> refreshedMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
        Map<String, String> refreshedClassMap = refreshedMap.get(MyClass.class);
        assertNotNull("Mapping for MyClass must still exist after second addition", refreshedClassMap);
        assertEquals("Existing mapping for 'foo' must remain unchanged",
                "getFoo", refreshedClassMap.get("foo"));
        assertEquals("New mapping for 'bar' must be present",
                "getBar", refreshedClassMap.get("bar"));
    }
}
