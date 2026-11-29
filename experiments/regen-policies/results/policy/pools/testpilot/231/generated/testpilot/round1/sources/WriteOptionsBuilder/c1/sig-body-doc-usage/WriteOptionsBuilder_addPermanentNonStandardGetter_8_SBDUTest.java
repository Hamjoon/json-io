package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SBDUTest {

    // A simple dummy class used only for testing
    private static class DummyClass {}

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static BASE_NONSTANDARD_GETTERS field from WriteOptionsBuilder
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, String>>) mapField.get(null);

        // Ensure a clean state for the test
        baseMap.clear();

        // -----------------------------------------------------------------
        // Call the method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(DummyClass.class, "foo", "getFoo");

        // -----------------------------------------------------------------
        // Verify that the map now contains the expected entry
        // -----------------------------------------------------------------
        assertTrue("BASE_NONSTANDARD_GETTERS should contain the DummyClass key",
                baseMap.containsKey(DummyClass.class));

        Map<String, String> inner = baseMap.get(DummyClass.class);
        assertNotNull("Inner map for DummyClass should not be null", inner);
        assertEquals("Inner map should contain exactly one entry", 1, inner.size());
        assertEquals("Method name should be stored correctly", "getFoo", inner.get("foo"));

        // -----------------------------------------------------------------
        // Add a second getter for the same class and verify merging behavior
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(DummyClass.class, "bar", "getBar");

        assertEquals("Inner map should now contain two entries", 2, inner.size());
        assertEquals("Second method name should be stored correctly", "getBar", inner.get("bar"));

        // Clean up after test to avoid side‑effects on other tests
        baseMap.clear();
    }
}
