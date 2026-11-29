package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    // Simple dummy class used for aliasing
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "AliasDummy";

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(Dummy.class, alias);

        // Assert that the fluent API returns the same builder instance
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance – the alias map lives inside the built options,
        // not directly on the builder.
        ReadOptions options = builder.build();

        // Use reflection to inspect the internal alias map inside ReadOptions
        Field aliasMapField = ReadOptions.class.getDeclaredField("typeAliases");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the class name as a key",
                aliasMap.containsKey(Dummy.class.getName()));
        assertEquals("Alias map should map the class name to the provided alias",
                alias, aliasMap.get(Dummy.class.getName()));
    }
}
