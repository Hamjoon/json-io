package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange: obtain the internal BASE_ALIAS_MAPPINGS map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        String testKey = String.class.getName();
        String testAlias = "myStringAlias";

        // Preserve any existing entry for the test key so we can restore it later
        String originalValue = aliasMap.get(testKey);

        try {
            // Act: add a permanent alias for String.class
            ReadOptionsBuilder.addPermanentAlias(String.class, testAlias);

            // Assert: the map now contains the expected alias
            assertTrue("Alias map should contain the test key", aliasMap.containsKey(testKey));
            assertEquals("Alias map should contain the correct alias value",
                         testAlias, aliasMap.get(testKey));
        } finally {
            // Cleanup: restore the original state of the map
            if (originalValue != null) {
                aliasMap.put(testKey, originalValue);
            } else {
                aliasMap.remove(testKey);
            }
        }
    }
}
