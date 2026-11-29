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

        // Assert: the resulting ReadOptions (or its builder) must contain the alias mapping.
        // Try a public accessor first; if none exists, fall back to reflection.
        Map<String, Class<?>> aliasMap = null;

        // 1️⃣ Try a public getter on ReadOptions
        try {
            aliasMap = (Map<String, Class<?>>) options.getClass()
                    .getMethod("getTypeAliases")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // 2️⃣ Try a public getter on the builder (some versions expose it there)
            try {
                aliasMap = (Map<String, Class<?>>) builder.getClass()
                        .getMethod("getTypeAliases")
                        .invoke(builder);
            } catch (NoSuchMethodException ignored2) {
                // 3️⃣ Fall back to direct field access on the builder (field name may vary)
                Field f;
                try {
                    f = builder.getClass().getDeclaredField("typeAliases");
                } catch (NoSuchFieldException e) {
                    // older/newer versions may use a different name
                    f = builder.getClass().getDeclaredField("typeAliasMap");
                }
                f.setAccessible(true);
                //noinspection unchecked
                aliasMap = (Map<String, Class<?>>) f.get(builder);
            }
        }

        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the registered alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class", targetType, aliasMap.get(alias));
    }
}
