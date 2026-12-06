package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_38_SBTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange: create a builder and add several alias → type name mappings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The API for adding an alias is `aliasTypeName(alias, typeName)`.
        builder.aliasTypeName("A", "com.example.Foo");
        builder.aliasTypeName("B", "com.example.Bar");
        builder.aliasTypeName("C", "org.test.FooBar");
        builder.aliasTypeName("D", "com.example.sub.SubFoo");

        // Act: remove all alias entries whose *type name* matches the regex pattern
        // "com.example.*" is a wildcard, but the implementation expects a regular expression.
        // The correct regex for "starts with com.example." is "com\\.example\\..*".
        builder.removeAliasTypeNameMatching("com\\.example\\..*");

        // Use reflection to obtain the internal alias map from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert: only the entry whose type name does NOT match the pattern remains
        assertEquals("Only one entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be the one with type name org.test.FooBar",
                aliasMap.containsKey("C") && "org.test.FooBar".equals(aliasMap.get("C")));

        // Also verify that the removed keys are indeed gone
        assertFalse(aliasMap.containsKey("A"));
        assertFalse(aliasMap.containsKey("B"));
        assertFalse(aliasMap.containsKey("D"));
    }
}
