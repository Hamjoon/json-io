package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SBDTest {

    // Simple test classes to use as alias targets
    public static class Foo {}
    public static class Bar {}

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Build a WriteOptionsBuilder and register two aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // NOTE: the correct signature for adding an alias in WriteOptionsBuilder is
        // alias(Class<?> type, String alias) – not alias(String, Class<?>)
        builder.alias(Foo.class, "F");
        builder.alias(Bar.class, "B");

        // Access the internal alias map via reflection
        Object options = getField(builder, "options");
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getField(options, "aliasTypeNames");

        // Verify both aliases are present initially
        assertTrue("Alias map should contain Foo entry", aliasMap.containsKey(Foo.class.getName()));
        assertTrue("Alias map should contain Bar entry", aliasMap.containsKey(Bar.class.getName()));
        assertEquals("Alias for Foo should be 'F'", "F", aliasMap.get(Foo.class.getName()));
        assertEquals("Alias for Bar should be 'B'", "B", aliasMap.get(Bar.class.getName()));

        // Remove only the Foo alias using an exact match pattern
        builder.removeAliasTypeNamesMatching(Foo.class.getName());

        // Verify Foo entry was removed, Bar remains
        assertFalse("Alias map should no longer contain Foo entry", aliasMap.containsKey(Foo.class.getName()));
        assertTrue("Alias map should still contain Bar entry", aliasMap.containsKey(Bar.class.getName()));

        // Now remove any remaining aliases using a wildcard pattern
        builder.removeAliasTypeNamesMatching("com.cedarsoftware.io.*");

        // Verify the map is now empty
        assertTrue("Alias map should be empty after wildcard removal", aliasMap.isEmpty());
    }

    /**
     * Helper to read a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
