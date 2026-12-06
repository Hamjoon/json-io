package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_STest {

    // Simple POJO used for alias registration
    public static class Foo {
        public int a = 1;
    }

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1) Build options with an alias for Foo and verify the alias is present
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The correct method name in WriteOptionsBuilder is addAlias, not addAliasTypeName
        builder.addAlias(Foo.class, "FooAlias");

        WriteOptions before = builder.build();

        // Use reflection to obtain the internal alias map (the field is package‑private)
        Field aliasField = WriteOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMapBefore = (Map<Class<?>, String>) aliasField.get(before);

        assertNotNull("Alias map should not be null", aliasMapBefore);
        assertTrue("Alias map should contain the Foo alias before removal",
                aliasMapBefore.containsValue("FooAlias"));

        // -----------------------------------------------------------------
        // 2) Remove alias entries whose alias matches the supplied pattern
        // -----------------------------------------------------------------
        builder.removeAliasTypeNamesMatching("Foo.*"); // pattern matches "FooAlias"

        WriteOptions after = builder.build();

        // Retrieve the alias map again after the removal operation
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMapAfter = (Map<Class<?>, String>) aliasField.get(after);

        assertNotNull("Alias map should still be non‑null after removal", aliasMapAfter);
        assertFalse("Alias map should no longer contain the Foo alias after removal",
                aliasMapAfter.containsValue("FooAlias"));
    }
}
