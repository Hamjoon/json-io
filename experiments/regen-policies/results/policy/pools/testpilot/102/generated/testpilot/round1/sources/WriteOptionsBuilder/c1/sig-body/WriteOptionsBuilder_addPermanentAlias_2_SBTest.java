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

    // Simple dummy class used for alias testing
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Add a permanent alias for the Dummy class
        String expectedAlias = "myDummyAlias";
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, expectedAlias);

        // Verify that the alias was stored correctly
        String key = Dummy.class.getName();
        assertTrue("Alias map should contain the Dummy class name as a key", aliasMap.containsKey(key));
        assertEquals("Alias value should match the one supplied", expectedAlias, aliasMap.get(key));

        // Adding a second alias for the same class should overwrite the previous entry
        String newAlias = "newDummyAlias";
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, newAlias);
        assertEquals("Alias should be overwritten with the new value", newAlias, aliasMap.get(key));
    }
}
