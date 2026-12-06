package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBUTest {

    // A simple dummy class used only for this test
    private static class Dummy {}

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the internal map that stores permanent non‑standard getters
        // -----------------------------------------------------------------
        Field baseField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap =
                (Map<Class<?>, Map<String, String>>) baseField.get(null);

        // -----------------------------------------------------------------
        // 2. Ensure a clean state for the Dummy class
        // -----------------------------------------------------------------
        baseMap.remove(Dummy.class);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "myField", "myMethod");

        // -----------------------------------------------------------------
        // 4. Verify that the entry was added correctly
        // -----------------------------------------------------------------
        Map<String, String> inner = baseMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy should exist after adding a getter", inner);
        assertEquals("myMethod", inner.get("myField"));
        assertEquals("Inner map should contain exactly one entry", 1, inner.size());

        // -----------------------------------------------------------------
        // 5. Add a second getter for the same class and verify accumulation
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "anotherField", "anotherMethod");
        assertEquals("Inner map should now contain two entries", 2, inner.size());
        assertEquals("anotherMethod", inner.get("anotherField"));
    }
}
