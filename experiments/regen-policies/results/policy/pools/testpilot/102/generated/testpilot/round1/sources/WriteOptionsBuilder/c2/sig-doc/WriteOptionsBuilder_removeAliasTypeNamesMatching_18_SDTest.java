package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and add a couple of type aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addAlias("com.example.Foo", "FooAlias");
        builder.addAlias("com.example.Bar", "BarAlias");
        builder.addAlias("org.sample.FooBar", "FooBarAlias");

        // Act – remove aliases whose fully‑qualified type name starts with "com.example.F"
        builder.removeAliasTypeNamesMatching("com.example.F*");

        // Use reflection to obtain the internal alias map (named "typeAliases" in the source)
        Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(builder);

        // Assert – the matching entry has been removed, others remain
        assertFalse("Alias for com.example.Foo should have been removed",
                aliasMap.containsKey("com.example.Foo"));
        assertTrue("Alias for com.example.Bar should remain",
                aliasMap.containsKey("com.example.Bar"));
        assertTrue("Alias for org.sample.FooBar should remain",
                aliasMap.containsKey("org.sample.FooBar"));
    }
}
