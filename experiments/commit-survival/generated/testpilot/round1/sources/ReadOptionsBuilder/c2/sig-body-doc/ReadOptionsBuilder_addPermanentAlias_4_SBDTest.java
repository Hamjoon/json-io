package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static map that stores the permanent aliases
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Choose a class and alias for the test
        Class<?> testClass = String.class;
        String testAlias = "Str";

        // Preserve any existing entry for the test class so we can restore it later
        String originalValue = aliasMap.get(testClass.getName());

        try {
            // Ensure the map does not already contain the test entry
            aliasMap.remove(testClass.getName());

            // Call the method under test
            ReadOptionsBuilder.addPermanentAlias(testClass, testAlias);

            // Verify that the alias was added correctly
            assertTrue("Alias map should contain the test class name",
                    aliasMap.containsKey(testClass.getName()));
            assertEquals("Alias map should map the class name to the provided alias",
                    testAlias, aliasMap.get(testClass.getName()));
        } finally {
            // Clean up: restore the original state of the map
            if (originalValue != null) {
                aliasMap.put(testClass.getName(), originalValue);
            } else {
                aliasMap.remove(testClass.getName());
            }
        }
    }
}
