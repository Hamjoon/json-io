package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(String, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_19_STest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – register an alias for a fully‑qualified type name that actually exists.
        // Using java.lang.String guarantees the class is present on the classpath.
        String typeName = String.class.getName();   // "java.lang.String"
        String alias = "StringAlias";
        WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Verify that the builder returns itself (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to obtain the internal map that stores the aliases.
        // The field name in the current Cedar library is "typeAliases".
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        // Assert that the map contains the expected entry
        assertNotNull("Alias map should have been created", aliasMap);
        assertTrue("Alias map should contain the registered type name", aliasMap.containsKey(typeName));
        assertEquals("Alias map should map the type name to the provided alias", alias, aliasMap.get(typeName));
    }
}
