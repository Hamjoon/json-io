package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBTest {

    // Simple class used as a key in the internal map
    private static class Sample {}

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain a reference to the private static field that holds the
        //    permanent non‑standard setters map.
        // -----------------------------------------------------------------
        Field baseMapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) baseMapField.get(null);

        // Ensure a clean state for the test class
        baseMap.remove(Sample.class);

        // -----------------------------------------------------------------
        // 2. Add the first permanent non‑standard setter
        // -----------------------------------------------------------------
        String firstField = "firstField";
        String firstAlias = "firstAlias";
        ReadOptionsBuilder.addPermanentNonStandardSetter(Sample.class, firstField, firstAlias);

        // Verify that the outer map now contains an entry for Sample.class
        assertTrue("BASE_NONSTANDARD_SETTERS should contain the test class",
                baseMap.containsKey(Sample.class));

        // Verify the inner map contains the correct mapping
        Map<String, String> innerMap = baseMap.get(Sample.class);
        assertNotNull("Inner map for Sample.class must not be null", innerMap);
        assertEquals("Alias for firstField is incorrect", firstAlias, innerMap.get(firstField));

        // -----------------------------------------------------------------
        // 3. Add a second permanent non‑standard setter for the same class
        // -----------------------------------------------------------------
        String secondField = "secondField";
        String secondAlias = "secondAlias";
        ReadOptionsBuilder.addPermanentNonStandardSetter(Sample.class, secondField, secondAlias);

        // The inner map should now contain both entries
        assertEquals("Inner map should contain two entries", 2, innerMap.size());
        assertEquals("Alias for secondField is incorrect", secondAlias, innerMap.get(secondField));
        assertEquals("Alias for firstField should remain unchanged", firstAlias, innerMap.get(firstField));

        // -----------------------------------------------------------------
        // 4. Clean up – remove the test entry so other tests are not affected
        // -----------------------------------------------------------------
        baseMap.remove(Sample.class);
    }
}
