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

        // Assert: the specific matching entries have been removed
        assertFalse("Alias map should not contain FooAlias after removal", aliasMap.containsKey("FooAlias"));
        assertFalse("Alias map should not contain BarAlias after removal", aliasMap.containsKey("BarAlias"));
        assertFalse("Alias map should not contain QuxAlias after removal", aliasMap.containsKey("QuxAlias"));

        // The non‑matching entry should still be present
        assertTrue("Alias map should contain the non‑matching entry BazAlias", aliasMap.containsKey("BazAlias"));
        assertEquals("org.test.Baz", aliasMap.get("BazAlias"));
    }
}
