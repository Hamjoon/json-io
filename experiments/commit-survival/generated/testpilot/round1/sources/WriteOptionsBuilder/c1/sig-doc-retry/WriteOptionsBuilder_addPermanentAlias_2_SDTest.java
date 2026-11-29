package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test that {@link WriteOptionsBuilder#addPermanentAlias(Class, String)} correctly registers a permanent
 * alias that is then visible in newly built {@link WriteOptions} instances.
 *
 * The test uses reflection to obtain the internal {@code classAliases} map from {@link WriteOptions}
 * because the public API does not expose it directly in the version under test.
 */
public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    /**
     * Retrieves the internal class‑alias map from a {@link WriteOptions} instance via reflection.
     *
     * @param options the WriteOptions instance
     * @return the map of alias name → class
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getClassAliases(WriteOptions options) {
        try {
            Field field = WriteOptions.class.getDeclaredField("classAliases");
            field.setAccessible(true);
            return (Map<String, Class<?>>) field.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access classAliases field", e);
        }
    }

    @Test
    public void testAddPermanentAlias() {
        // Simple class used for the alias test
        class Dummy {}

        // Verify that the alias is not present before we add it
        WriteOptions before = WriteOptionsBuilder.newBuilder().build();
        Map<String, Class<?>> beforeMap = getClassAliases(before);
        assertFalse("Alias should not exist before adding it",
                beforeMap.containsKey("DummyAlias"));

        // Add a permanent alias for Dummy
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "DummyAlias");

        // Build a new WriteOptions instance – it should contain the permanent alias
        WriteOptions after = WriteOptionsBuilder.newBuilder().build();
        Map<String, Class<?>> afterMap = getClassAliases(after);
        assertTrue("Alias should exist after adding it",
                afterMap.containsKey("DummyAlias"));
        assertEquals("Alias should map to the correct class",
                Dummy.class, afterMap.get("DummyAlias"));
    }
}
