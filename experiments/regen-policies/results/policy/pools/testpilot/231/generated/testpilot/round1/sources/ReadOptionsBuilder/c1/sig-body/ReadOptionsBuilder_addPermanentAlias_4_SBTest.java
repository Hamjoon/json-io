package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class ReadOptionsBuilder_addPermanentAlias_4_SBTest {

    // Simple dummy class used for aliasing
    private static class DummyClass {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static map that holds the alias mappings
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure the map does not already contain an entry for DummyClass
        String dummyKey = DummyClass.class.getName();
        aliasMap.remove(dummyKey); // clean up any previous state

        assertFalse("Pre‑condition: map should not contain the dummy key", aliasMap.containsKey(dummyKey));

        // Add a permanent alias for DummyClass
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, "myAlias");

        // Verify that the alias was added correctly
        assertTrue("Alias map should contain the dummy key after addition", aliasMap.containsKey(dummyKey));
        assertEquals("Alias value should match the one supplied", "myAlias", aliasMap.get(dummyKey));

        // Add a second alias for the same class to ensure it overwrites the previous one
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, "newAlias");

        // Verify that the value was updated
        assertEquals("Alias value should be updated to the new alias", "newAlias", aliasMap.get(dummyKey));
    }
}
