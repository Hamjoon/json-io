package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Populate the map with known entries
        // The value (alias) is what the removal logic matches against
        aliasMap.put("com.example.Foo", "com.mycompany.FooAlias");
        aliasMap.put("com.example.Bar", "OtherAlias");
        aliasMap.put("org.test.Baz", "com.mycompany.BazAlias");

        // Verify initial state
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsValue("com.mycompany.FooAlias"));
        assertTrue(aliasMap.containsValue("OtherAlias"));
        assertTrue(aliasMap.containsValue("com.mycompany.BazAlias"));

        // Invoke the method under test with a wildcard pattern that matches the two aliases
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // After removal, only the entry whose alias does NOT match the pattern should remain
        assertEquals(1, aliasMap.size());
        assertFalse(aliasMap.containsValue("com.mycompany.FooAlias"));
        assertFalse(aliasMap.containsValue("com.mycompany.BazAlias"));
        assertTrue(aliasMap.containsValue("OtherAlias"));
    }
}
