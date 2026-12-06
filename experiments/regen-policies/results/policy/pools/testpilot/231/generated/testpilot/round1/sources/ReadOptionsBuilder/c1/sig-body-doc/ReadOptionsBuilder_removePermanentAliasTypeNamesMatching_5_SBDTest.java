package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Populate the map with known entries
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");

        // Verify initial state
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsValue("FooAlias"));
        assertTrue(aliasMap.containsValue("BarAlias"));
        assertTrue(aliasMap.containsValue("BazAlias"));

        // Remove aliases whose alias name matches the pattern "Foo*"
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Foo*");

        // After removal, only the entries whose values do NOT match the pattern should remain
        assertEquals(2, aliasMap.size());
        assertFalse(aliasMap.containsValue("FooAlias"));
        assertTrue(aliasMap.containsValue("BarAlias"));
        assertTrue(aliasMap.containsValue("BazAlias"));

        // Call the method with a pattern that matches nothing and ensure the map stays unchanged
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("NonExistent*");
        assertEquals(2, aliasMap.size());
        assertTrue(aliasMap.containsValue("BarAlias"));
        assertTrue(aliasMap.containsValue("BazAlias"));
    }
}
