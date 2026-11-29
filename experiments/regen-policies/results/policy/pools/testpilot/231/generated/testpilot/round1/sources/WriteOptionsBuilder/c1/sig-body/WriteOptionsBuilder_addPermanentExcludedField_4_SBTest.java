package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBTest {

    // Simple dummy classes for testing
    private static class DummyA {}
    private static class DummyB {}

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Obtain the internal map that stores permanent excluded fields
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, Set<String>> baseMap = (ConcurrentMap<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the classes we are going to use
        baseMap.remove(DummyA.class);
        baseMap.remove(DummyB.class);

        try {
            // Initially there should be no entry for DummyA
            assertNull("Map should not contain DummyA before adding", baseMap.get(DummyA.class));

            // Add first excluded field for DummyA
            WriteOptionsBuilder.addPermanentExcludedField(DummyA.class, "firstField");
            Set<String> fieldsA = baseMap.get(DummyA.class);
            assertNotNull("Map should contain DummyA after adding", fieldsA);
            assertEquals("Exactly one field should be stored", 1, fieldsA.size());
            assertTrue("Stored field should be 'firstField'", fieldsA.contains("firstField"));

            // Add a second excluded field for the same class
            WriteOptionsBuilder.addPermanentExcludedField(DummyA.class, "secondField");
            fieldsA = baseMap.get(DummyA.class);
            assertEquals("Two fields should be stored after second addition", 2, fieldsA.size());
            assertTrue("Stored fields should contain 'secondField'", fieldsA.contains("secondField"));
            assertTrue("Stored fields should still contain 'firstField'", fieldsA.contains("firstField"));

            // Adding a field for a different class must not affect DummyA's set
            WriteOptionsBuilder.addPermanentExcludedField(DummyB.class, "onlyFieldB");
            Set<String> fieldsB = baseMap.get(DummyB.class);
            assertNotNull("Map should contain DummyB after adding", fieldsB);
            assertEquals("DummyB should have exactly one field", 1, fieldsB.size());
            assertTrue("Stored field for DummyB should be 'onlyFieldB'", fieldsB.contains("onlyFieldB"));

            // Verify DummyA's set is unchanged by DummyB's addition
            fieldsA = baseMap.get(DummyA.class);
            assertEquals("DummyA should still have two fields", 2, fieldsA.size());
            assertTrue(fieldsA.containsAll(java.util.Arrays.asList("firstField", "secondField")));
        } finally {
            // Clean up to avoid side‑effects on other tests
            baseMap.remove(DummyA.class);
            baseMap.remove(DummyB.class);
        }
    }
}
