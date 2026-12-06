package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBDTest {

    // Simple dummy class used only for testing
    private static class Dummy {}

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange: ensure the internal map is clean for our Dummy class
        Field internalField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) internalField.get(null);
        // Remove any previous entries for a clean start
        baseMap.remove(Dummy.class);

        try {
            // Act: add two different non‑standard getters for the same class
            WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "firstField", "firstMethod");
            WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "secondField", "secondMethod");

            // Assert: the outer map now contains an entry for Dummy.class
            assertTrue("BASE_NONSTANDARD_GETTERS should contain Dummy.class", baseMap.containsKey(Dummy.class));

            // Retrieve the inner map for Dummy.class
            Map<String, String> inner = baseMap.get(Dummy.class);
            assertNotNull("Inner map for Dummy.class should not be null", inner);

            // Verify both field‑to‑method mappings are present
            assertEquals("firstMethod", inner.get("firstField"));
            assertEquals("secondMethod", inner.get("secondField"));
            // Also verify the inner map size is exactly 2
            assertEquals(2, inner.size());
        } finally {
            // Clean‑up: remove the test entry so other tests are not affected
            baseMap.remove(Dummy.class);
        }
    }
}
