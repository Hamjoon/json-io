package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#aliasTypeName(String, String)}.
 */
public class ReadOptionsBuilder_aliasTypeName_38_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.MyClass", "MyAlias");

        // Assert that the builder returns itself for chaining
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Build the ReadOptions instance – the alias map lives inside the built options,
        // not directly in the builder.
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal alias map.
        // The field name in json‑io is currently "typeAliases". If the implementation
        // changes, we also try a fallback name "typeAliasMap".
        Field aliasField;
        try {
            aliasField = ReadOptions.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            aliasField = ReadOptions.class.getDeclaredField("typeAliasMap");
        }
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

        // Verify that the alias was stored correctly
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the original type name as a key",
                aliasMap.containsKey("com.example.MyClass"));
        assertEquals("Alias map should map the type name to the provided alias",
                "MyAlias", aliasMap.get("com.example.MyClass"));
    }
}
