package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static map that stores the alias mappings
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Preserve any existing entry for the test class to avoid side‑effects
        String testKey = String.class.getName();
        String originalValue = aliasMap.get(testKey);
        try {
            // Ensure the map does not already contain our test alias
            aliasMap.remove(testKey);

            // First addition
            ReadOptionsBuilder.addPermanentAlias(String.class, "myString");
            assertTrue("Alias map should contain the key after first addition", aliasMap.containsKey(testKey));
            assertEquals("Alias value should match the first added alias", "myString", aliasMap.get(testKey));

            // Second addition with a different alias (should overwrite)
            ReadOptionsBuilder.addPermanentAlias(String.class, "newString");
            assertTrue("Alias map should still contain the key after second addition", aliasMap.containsKey(testKey));
            assertEquals("Alias value should be overwritten by the second alias", "newString", aliasMap.get(testKey));
        } finally {
            // Restore original state to keep test isolation
            if (originalValue != null) {
                aliasMap.put(testKey, originalValue);
            } else {
                aliasMap.remove(testKey);
            }
        }
    }
}
