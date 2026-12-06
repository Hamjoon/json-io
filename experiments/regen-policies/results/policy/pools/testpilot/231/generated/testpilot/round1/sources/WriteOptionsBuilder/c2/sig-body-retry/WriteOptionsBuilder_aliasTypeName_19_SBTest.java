package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an alias and capture the returned builder (fluent API)
        // Use a real class that is guaranteed to exist on the classpath.
        WriteOptionsBuilder returned = builder.aliasTypeName("java.lang.String", "StringAlias");

        // Assert: the returned builder is the same instance (fluent)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores the aliases
        Field aliasesField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliases = (Map<String, String>) aliasesField.get(builder);

        // Verify that the alias was correctly recorded
        assertNotNull("typeAliases map should have been created", aliases);
        assertEquals("Alias for the type should be stored", "StringAlias", aliases.get("java.lang.String"));
        assertEquals("typeAliases map should contain exactly one entry", 1, aliases.size());
    }
}
