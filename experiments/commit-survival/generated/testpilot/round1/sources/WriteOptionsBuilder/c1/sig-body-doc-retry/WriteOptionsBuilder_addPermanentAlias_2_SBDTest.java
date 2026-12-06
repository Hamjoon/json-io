package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBDTest {

    // a simple dummy class used for aliasing
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state for the test
        aliasMap.clear();

        // -----------------------------------------------------------------
        // 2. Add a permanent alias for the Dummy class
        // -----------------------------------------------------------------
        String expectedAlias = "MyDummy";
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, expectedAlias);

        // -----------------------------------------------------------------
        // 3. Verify that the static map now contains the expected entry
        // -----------------------------------------------------------------
        String key = Dummy.class.getName();
        assertTrue("Alias map should contain the Dummy class name as a key", aliasMap.containsKey(key));
        assertEquals("Alias for Dummy class should be the one we added", expectedAlias, aliasMap.get(key));

        // -----------------------------------------------------------------
        // 4. Add a second alias for the same class and verify it overwrites
        // -----------------------------------------------------------------
        String newAlias = "AnotherDummy";
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, newAlias);
        assertEquals("Alias should be overwritten with the new value", newAlias, aliasMap.get(key));

        // -----------------------------------------------------------------
        // 5. Verify that a newly created WriteOptionsBuilder inherits the permanent alias
        // -----------------------------------------------------------------
        // Use the public constructor (or a static factory method if available) to obtain a builder instance.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The builder copies the static map into its own instance map; we can inspect it via reflection
        Field instanceMapField = WriteOptionsBuilder.class.getDeclaredField("aliasMappings");
        instanceMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> instanceMap = (Map<String, String>) instanceMapField.get(builder);
        assertNotNull("Builder's aliasMappings should not be null", instanceMap);
        assertEquals("Builder should contain the permanent alias for Dummy", newAlias, instanceMap.get(key));
    }
}
