package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typeName = "com.example.Foo";
        String alias = "FooAlias";

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert that the builder returns itself for fluent chaining
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal alias map.
        // The field name in json‑io's ReadOptionsBuilder is "typeAliases".
        Field mapField;
        try {
            mapField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            // Fallback to a possible alternative name used in older versions.
            mapField = ReadOptionsBuilder.class.getDeclaredField("aliases");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        // Verify that the alias map contains exactly one entry and that it maps the alias to the type name.
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the alias as a key", aliasMap.containsKey(alias));
        assertEquals("Alias map should map alias to the original type name", typeName, aliasMap.get(alias));
    }
}
