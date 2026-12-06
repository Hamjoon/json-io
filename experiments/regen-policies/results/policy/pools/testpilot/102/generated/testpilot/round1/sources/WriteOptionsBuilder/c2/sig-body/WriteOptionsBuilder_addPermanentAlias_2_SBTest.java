package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_addPermanentAlias_2_SBTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange: pick a class and an alias
        Class<?> testClass = WriteOptionsBuilder_addPermanentAlias_2_SBTest.class;
        String alias = "MyTestAlias";

        // Use reflection to access the private static BASE_ALIAS_MAPPINGS field
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original state and start with a clean map
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            baseAliasMap.clear();

            // Act: add the permanent alias
            WriteOptionsBuilder.addPermanentAlias(testClass, alias);

            // Assert: the map contains the expected entry
            assertTrue("BASE_ALIAS_MAPPINGS should contain the class name as key",
                    baseAliasMap.containsKey(testClass.getName()));
            assertEquals("Alias value should match the one provided",
                    alias, baseAliasMap.get(testClass.getName()));
        } finally {
            // Restore original map to avoid side‑effects on other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
