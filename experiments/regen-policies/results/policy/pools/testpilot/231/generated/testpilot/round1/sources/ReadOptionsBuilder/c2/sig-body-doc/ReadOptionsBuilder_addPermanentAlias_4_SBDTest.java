package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange
        Class<?> sourceClass = java.util.ArrayList.class;
        String alias = "ArrayListAlias";

        // Use reflection to obtain the private static BASE_ALIAS_MAPPINGS map
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure the map does not already contain the test entry
        String previous = aliasMap.remove(sourceClass.getName());

        try {
            // Act
            ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

            // Assert
            assertTrue("Alias map should contain the source class name after adding",
                    aliasMap.containsKey(sourceClass.getName()));
            assertEquals("Alias value should match the one provided",
                    alias, aliasMap.get(sourceClass.getName()));
        } finally {
            // Cleanup: restore previous state to avoid side‑effects for other tests
            if (previous != null) {
                aliasMap.put(sourceClass.getName(), previous);
            } else {
                aliasMap.remove(sourceClass.getName());
            }
        }
    }
}
