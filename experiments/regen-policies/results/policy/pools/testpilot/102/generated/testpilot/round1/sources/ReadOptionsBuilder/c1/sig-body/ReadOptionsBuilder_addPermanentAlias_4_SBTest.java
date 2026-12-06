package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange: pick a class and an alias
        Class<?> sourceClass = String.class;
        String alias = "MyStringAlias";

        // Use reflection to obtain the private static BASE_ALIAS_MAPPINGS field
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve any existing value for the test class name so we can restore it later
        String originalValue = baseAliasMap.get(sourceClass.getName());

        try {
            // Act: add the permanent alias
            ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

            // Assert: the map now contains the expected entry
            assertTrue("BASE_ALIAS_MAPPINGS should contain the key after addPermanentAlias",
                    baseAliasMap.containsKey(sourceClass.getName()));
            assertEquals("Alias stored in BASE_ALIAS_MAPPINGS is not as expected",
                    alias, baseAliasMap.get(sourceClass.getName()));

            // Act again: change the alias for the same class to verify overwriting works
            String newAlias = "AnotherAlias";
            ReadOptionsBuilder.addPermanentAlias(sourceClass, newAlias);

            // Assert: the map reflects the new alias
            assertEquals("Alias should be overwritten with the new value",
                    newAlias, baseAliasMap.get(sourceClass.getName()));
        } finally {
            // Cleanup: restore the original state to avoid side‑effects for other tests
            if (originalValue == null) {
                baseAliasMap.remove(sourceClass.getName());
            } else {
                baseAliasMap.put(sourceClass.getName(), originalValue);
            }
        }
    }
}
