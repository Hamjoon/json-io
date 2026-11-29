package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Choose a class and an alias
        Class<?> sourceClass = java.util.ArrayList.class;
        String alias = "ArrayListAlias";

        // Access the private static BASE_ALIAS_MAPPINGS field
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure the map does not already contain the test entry
        String originalValue = aliasMap.remove(sourceClass.getName());

        try {
            // Verify the map is clean for this key
            assertNull("Pre‑condition: map should not contain the key before test", aliasMap.get(sourceClass.getName()));

            // Call the method under test
            ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

            // Verify that the alias was added
            assertEquals("Alias should be stored for the class name", alias, aliasMap.get(sourceClass.getName()));

            // Add a second alias for the same class to ensure it overwrites the previous one
            String newAlias = "NewArrayListAlias";
            ReadOptionsBuilder.addPermanentAlias(sourceClass, newAlias);
            assertEquals("Alias should be overwritten with the new value", newAlias, aliasMap.get(sourceClass.getName()));
        } finally {
            // Clean up: restore original state to avoid side‑effects for other tests
            if (originalValue != null) {
                aliasMap.put(sourceClass.getName(), originalValue);
            } else {
                aliasMap.remove(sourceClass.getName());
            }
        }
    }
}
