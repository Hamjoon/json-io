package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_STest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and register an alias for a known class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetType = String.class;
        String alias = "myStringAlias";

        // Act: add the alias and build the ReadOptions instance
        builder.aliasTypeName(targetType, alias);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must contain the alias mapping.
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        Map<String, Class<?>> aliasMap = null;
        try {
            // json‑io 5.x provides a public getter; use it if present
            aliasMap = (Map<String, Class<?>>) options.getClass()
                    .getMethod("getTypeAliases")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – access the private field directly
            Field f = options.getClass().getDeclaredField("typeAliases");
            f.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, Class<?>>) f.get(options);
        }

        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the registered alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class", targetType, aliasMap.get(alias));
    }
}
