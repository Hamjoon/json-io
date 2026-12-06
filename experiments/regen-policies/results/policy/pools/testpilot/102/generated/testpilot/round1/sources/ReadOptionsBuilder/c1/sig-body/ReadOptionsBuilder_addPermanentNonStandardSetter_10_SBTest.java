package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Obtain the private static BASE_NONSTANDARD_SETTERS field via reflection
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) baseField.get(null);

        // Preserve any existing entry for Dummy so we can restore it after the test
        Map<String, String> original = baseMap.remove(Dummy.class);

        try {
            // Ensure the map is clean for this test
            assertNull("Pre‑condition: no entry for Dummy should exist", baseMap.get(Dummy.class));

            // First addition
            ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "fieldOne", "aliasOne");

            Map<String, String> setters = baseMap.get(Dummy.class);
            assertNotNull("Map for Dummy should have been created", setters);
            assertEquals("Map should contain exactly one entry after first addition", 1, setters.size());
            assertEquals("aliasOne", setters.get("fieldOne"));

            // Second addition for the same class
            ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "fieldTwo", "aliasTwo");

            setters = baseMap.get(Dummy.class);
            assertNotNull("Map for Dummy should still exist", setters);
            assertEquals("Map should contain two entries after second addition", 2, setters.size());
            assertEquals("aliasOne", setters.get("fieldOne"));
            assertEquals("aliasTwo", setters.get("fieldTwo"));
        } finally {
            // Clean up: remove test data and restore any original state
            baseMap.remove(Dummy.class);
            if (original != null) {
                baseMap.put(Dummy.class, original);
            }
        }
    }
}
