package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_SBTest {

    // a simple dummy class used only for testing the map key
    private static class Dummy {}

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static BASE_NONSTANDARD_SETTERS map via reflection
        // -----------------------------------------------------------------
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) baseField.get(null);

        // Ensure a clean state for the Dummy class before we start
        baseMap.remove(Dummy.class);

        // -----------------------------------------------------------------
        // 2. Call the method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "originalName", "aliasName");

        // -----------------------------------------------------------------
        // 3. Verify that the entry was added correctly
        // -----------------------------------------------------------------
        Map<String, String> innerMap = baseMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy should have been created", innerMap);
        assertEquals("Alias for field should match the one supplied", "aliasName", innerMap.get("originalName"));
        assertTrue("Inner map should contain exactly one entry", innerMap.size() == 1);

        // -----------------------------------------------------------------
        // 4. Add a second field for the same class and verify both are present
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "secondField", "secondAlias");
        assertEquals("Inner map should now contain two entries", 2, innerMap.size());
        assertEquals("Second alias should be stored correctly", "secondAlias", innerMap.get("secondField"));

        // -----------------------------------------------------------------
        // 5. Clean up – remove the test data so it does not affect other tests
        // -----------------------------------------------------------------
        baseMap.remove(Dummy.class);
    }
}
