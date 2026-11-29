package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and register several alias → class name mappings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("FooAlias", "com.example.Foo");
        builder.aliasTypeName("BarAlias", "com.example.Bar");
        builder.aliasTypeName("BazAlias", "org.test.Baz");
        builder.aliasTypeName("QuxAlias", "com.example.sub.Qux");

        // Act: remove all alias entries whose class name matches the wildcard pattern
        builder.removeAliasTypeNameMatching("com.example.*");

        // Use reflection to obtain the internal alias map from the builder's options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert: only the non‑matching entry remains
        assertEquals("Only one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Alias map should contain the non‑matching entry", aliasMap.containsKey("BazAlias"));
        assertEquals("org.test.Baz", aliasMap.get("BazAlias"));

        // Also verify that none of the removed keys are present
        assertFalse(aliasMap.containsKey("FooAlias"));
        assertFalse(aliasMap.containsKey("BarAlias"));
        assertFalse(aliasMap.containsKey("QuxAlias"));
    }
}
