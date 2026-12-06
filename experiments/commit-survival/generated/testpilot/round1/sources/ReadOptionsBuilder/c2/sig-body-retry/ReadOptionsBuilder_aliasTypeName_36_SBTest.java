package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> type = java.util.ArrayList.class;
        String alias = "MyList";

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(type, alias);

        // Assert that the builder returns itself (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Build the ReadOptions instance so we can inspect the stored alias map
        ReadOptions options = builder.build();

        // The alias map lives inside ReadOptions (not the builder). Use reflection to obtain it.
        Field aliasField = ReadOptions.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

        // Verify that the alias was stored correctly: alias -> fully‑qualified type name
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the provided alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the type's fully‑qualified name",
                type.getName(), aliasMap.get(alias));
    }
}
