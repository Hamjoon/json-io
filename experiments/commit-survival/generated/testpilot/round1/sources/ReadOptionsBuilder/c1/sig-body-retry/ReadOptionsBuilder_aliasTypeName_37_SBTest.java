package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the returned builder is the same instance (fluent)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Build the ReadOptions instance – the alias map lives inside the built options,
        // not directly on the builder (the original test looked for a non‑existent field).
        ReadOptions options = builder.build();

        // Use reflection to inspect the private map that stores the aliases inside ReadOptions.
        Field aliasesField = ReadOptions.class.getDeclaredField("typeAliases");
        aliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliases = (Map<String, String>) aliasesField.get(options);

        // Verify that the alias was correctly recorded.
        assertNotNull("typeAliases map should have been created", aliases);
        assertEquals("Alias for com.example.Foo should be FooAlias",
                     "FooAlias", aliases.get("com.example.Foo"));

        // Adding a second alias should not replace the first one.
        builder.aliasTypeName("com.example.Bar", "BarAlias");
        // Re‑build to get the updated map
        options = builder.build();
        aliases = (Map<String, String>) aliasesField.get(options);

        assertEquals("First alias should still be present",
                     "FooAlias", aliases.get("com.example.Foo"));
        assertEquals("Second alias should be recorded",
                     "BarAlias", aliases.get("com.example.Bar"));
    }
}
