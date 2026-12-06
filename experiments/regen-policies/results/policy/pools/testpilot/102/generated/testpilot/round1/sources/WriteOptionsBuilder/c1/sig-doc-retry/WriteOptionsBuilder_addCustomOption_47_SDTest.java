package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_SDTest {

    /**
     * Retrieves the internal custom‑options map from a {@link WriteOptionsBuilder} instance.
     * The implementation of {@code WriteOptionsBuilder} may expose this map via a
     * {@code getCustomOptions()} method or as a private field with an implementation‑specific name.
     * This helper abstracts those details so the test remains robust against internal refactorings.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(WriteOptionsBuilder builder) throws Exception {
        // First try a public/protected accessor method (the library provides one in recent versions)
        try {
            Method accessor = WriteOptionsBuilder.class.getDeclaredMethod("getCustomOptions");
            accessor.setAccessible(true);
            return (Map<String, Object>) accessor.invoke(builder);
        } catch (NoSuchMethodException ignored) {
            // Fall back to field inspection – look for the first Map‑typed field
            for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    return (Map<String, Object>) field.get(builder);
                }
            }
            // If we get here the internal structure is not what we expect
            throw new IllegalStateException("Unable to locate custom options map in WriteOptionsBuilder");
        }
    }

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a custom option
        builder.addCustomOption("myKey", "myValue");

        // Obtain the internal custom‑options map (using the helper above)
        Map<String, Object> customOptions = getCustomOptionsMap(builder);

        // Verify that the option was stored correctly
        assertNotNull("Custom options map should not be null after adding an option", customOptions);
        assertTrue("Custom options should contain the added key", customOptions.containsKey("myKey"));
        assertEquals("Custom option value should match the one supplied", "myValue", customOptions.get("myKey"));

        // Add the same key with a null value – this should remove the entry
        builder.addCustomOption("myKey", null);

        // Re‑read the map (the same instance is used, but we read it again for clarity)
        Map<String, Object> afterRemoval = getCustomOptionsMap(builder);

        // Verify that the key has been removed
        assertFalse("Custom options should no longer contain the key after adding null", afterRemoval.containsKey("myKey"));
        // The map itself should still exist (empty) rather than being null
        assertNotNull("Custom options map should still exist after removal", afterRemoval);
    }
}
