package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Build the options object – the alias map lives in the built ReadOptions instance
        ReadOptions options = builder.build();

        // Try to obtain the alias map via a public getter first; if that fails, fall back to reflection.
        Map<String, String> aliasMap;
        try {
            // json‑io’s ReadOptions currently exposes a getTypeAliases() method.
            aliasMap = (Map<String, String>) options.getClass()
                    .getMethod("getTypeAliases")
                    .invoke(options);
        } catch (NoSuchMethodException e) {
            // No public getter – locate the internal field (name may differ between versions).
            Field mapField;
            try {
                mapField = options.getClass().getDeclaredField("typeAliases");
            } catch (NoSuchFieldException ex) {
                // Older versions used the name "aliases".
                mapField = options.getClass().getDeclaredField("aliases");
            }
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) mapField.get(options);
            aliasMap = map;
        }

        // Verify that the alias map contains exactly one entry and that it maps the alias to the type name.
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the alias as a key", aliasMap.containsKey(alias));
        assertEquals("Alias map should map alias to the original type name", typeName, aliasMap.get(alias));
    }
}
