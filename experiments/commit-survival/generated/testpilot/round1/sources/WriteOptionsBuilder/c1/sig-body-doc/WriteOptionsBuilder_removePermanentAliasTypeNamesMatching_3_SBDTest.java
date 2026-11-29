package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the static method {@code WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(String)}.
 * The test manipulates the internal {@code BASE_ALIAS_MAPPINGS} cache via reflection,
 * adds known entries, invokes the removal method with a wildcard pattern,
 * and verifies that only the matching entries are removed.
 */
public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Populate the map with a mixture of class names
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");
        aliasMap.put("com.example.sub.Qux", "QuxAlias");

        // Verify initial state
        assertEquals(4, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsKey("com.example.sub.Qux"));

        // Invoke the method under test with a wildcard pattern that should match
        // all entries whose class name starts with "com.example."
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // After removal, only the non‑matching entry should remain
        assertEquals(1, aliasMap.size());
        assertFalse(aliasMap.containsKey("com.example.Foo"));
        assertFalse(aliasMap.containsKey("com.example.Bar"));
        assertFalse(aliasMap.containsKey("com.example.sub.Qux"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
    }
}
