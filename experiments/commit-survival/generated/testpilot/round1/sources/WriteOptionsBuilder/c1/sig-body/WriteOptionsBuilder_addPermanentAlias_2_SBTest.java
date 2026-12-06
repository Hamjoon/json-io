package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAlias(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentAlias_2_SBTest {

    // Simple test class used as a key for the alias map.
    private static class DummyClass {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Preserve the original state so we can restore it after the test.
        String originalValue = aliasMap.get(DummyClass.class.getName());

        try {
            // Ensure the map does not already contain our test entry.
            aliasMap.remove(DummyClass.class.getName());

            // Call the method under test.
            WriteOptionsBuilder.addPermanentAlias(DummyClass.class, "MyAlias");

            // Verify that the alias was added correctly.
            assertTrue("Alias map should contain the test class name",
                    aliasMap.containsKey(DummyClass.class.getName()));
            assertEquals("Alias value should match the one supplied",
                    "MyAlias", aliasMap.get(DummyClass.class.getName()));
        } finally {
            // Restore the original state to avoid side‑effects for other tests.
            if (originalValue != null) {
                aliasMap.put(DummyClass.class.getName(), originalValue);
            } else {
                aliasMap.remove(DummyClass.class.getName());
            }
        }
    }
}
