package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(String, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_16_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a real class that is guaranteed to be on the classpath.
        String realClassName = "java.lang.String";
        String alias = "StringAlias";

        // Act: add an alias and capture the returned builder
        WriteOptionsBuilder returned = builder.aliasTypeName(realClassName, alias);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Assert 2: the internal alias map contains the expected entry.
        // The map is a private field named "typeAliases" inside WriteOptionsBuilder.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        assertNotNull("Alias map should have been created", aliasMap);
        assertTrue("Alias map should contain the added type name",
                aliasMap.containsKey(realClassName));
        assertEquals("Alias map should map the type name to the provided alias",
                alias, aliasMap.get(realClassName));
    }
}
