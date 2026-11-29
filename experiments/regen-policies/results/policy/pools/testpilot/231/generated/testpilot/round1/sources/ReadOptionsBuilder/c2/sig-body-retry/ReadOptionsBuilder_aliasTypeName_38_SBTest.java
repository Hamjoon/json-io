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
        String originalType = "com.example.Foo";
        String alias = "FooAlias";

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(originalType, alias);

        // Assert fluent API returns the same instance
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Locate the internal map that stores the alias information.
        // In json‑io the field is called "typeAliases".  If the implementation
        // changes we fall back to a heuristic search for a Map field that
        // contains the alias we just added.
        // -----------------------------------------------------------------
        Field aliasMapField;
        try {
            aliasMapField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            // Heuristic fallback – look for any Map field that now contains the alias.
            aliasMapField = null;
            for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<String, String> map = (Map<String, String>) f.get(builder);
                    if (map != null && map.containsKey(alias)) {
                        aliasMapField = f;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal alias map field", aliasMapField);
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);

        // Verify that the alias was stored correctly.
        assertTrue("Alias map should contain the alias key", aliasMap.containsKey(alias));
        assertEquals("Alias map should map alias to the original type name",
                originalType, aliasMap.get(alias));
    }
}
