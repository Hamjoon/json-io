package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SBTest {

    // A simple dummy class used only for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Obtain the private static map BASE_NOT_IMPORTED_FIELDS via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_IMPORTED_FIELDS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseMap = (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the Dummy class
        baseMap.remove(Dummy.class);

        // Verify that the map does not contain the Dummy class initially
        assertFalse("Map should not contain Dummy before adding", baseMap.containsKey(Dummy.class));

        // Add a permanent not‑imported field
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "firstField");

        // Verify that the entry now exists and contains the correct field name
        assertTrue("Map should contain Dummy after adding", baseMap.containsKey(Dummy.class));
        Set<String> fields = baseMap.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fields);
        assertTrue("Field set should contain 'firstField'", fields.contains("firstField"));
        assertEquals("Field set should contain exactly one entry", 1, fields.size());

        // Add a second field for the same class
        ReadOptionsBuilder.addPermanentNotImportedField(Dummy.class, "secondField");

        // Verify that both fields are present
        fields = baseMap.get(Dummy.class);
        assertNotNull("Field set for Dummy should still exist", fields);
        assertTrue("Field set should contain 'secondField'", fields.contains("secondField"));
        assertTrue("Field set should still contain 'firstField'", fields.contains("firstField"));
        assertEquals("Field set should contain exactly two entries", 2, fields.size());

        // Clean up: remove the test entry to avoid side effects on other tests
        baseMap.remove(Dummy.class);
    }
}
