package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add an alias for java.lang.String and capture the returned builder
        ReadOptionsBuilder returned = builder.aliasTypeName(String.class, "myString");

        // Assert – the method should be fluent (return the same instance)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use the public API to inspect the internal alias map
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getTypeAliases();

        // Verify that the alias was stored correctly
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertEquals("Alias for java.lang.String should be stored",
                "myString", aliasMap.get(String.class.getName()));

        // Add a second alias and verify both entries coexist
        builder.aliasTypeName(Integer.class, "myInt");
        // Re‑build to obtain the updated map
        aliasMap = builder.build().getTypeAliases();

        assertEquals("myInt", aliasMap.get(Integer.class.getName()));
        assertEquals("Both aliases should be present", 2, aliasMap.size());
    }
}
