package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_SBTest {

    // Simple class used as a key in the permanent non‑standard setter map
    private static class Sample {}

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the private static map and clear it so the test
        // starts from a known state.
        // -----------------------------------------------------------------
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) baseField.get(null);
        baseMap.clear();

        // -----------------------------------------------------------------
        // Act – add a permanent non‑standard setter for Sample.class
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(Sample.class, "myField", "myAlias");

        // -----------------------------------------------------------------
        // Assert – the outer map contains an entry for Sample.class and the
        // inner map contains the expected field‑to‑alias mapping.
        // -----------------------------------------------------------------
        assertTrue("Outer map should contain the Sample class", baseMap.containsKey(Sample.class));

        Map<String, String> inner = baseMap.get(Sample.class);
        assertNotNull("Inner map for Sample class must not be null", inner);
        assertEquals("Alias for 'myField' should be 'myAlias'", "myAlias", inner.get("myField"));

        // Adding a second mapping for the same class must not replace the first one
        ReadOptionsBuilder.addPermanentNonStandardSetter(Sample.class, "otherField", "otherAlias");
        assertEquals("First mapping must still be present", "myAlias", inner.get("myField"));
        assertEquals("Second mapping must be added", "otherAlias", inner.get("otherField"));
        assertEquals("Inner map should now contain exactly two entries", 2, inner.size());
    }
}
