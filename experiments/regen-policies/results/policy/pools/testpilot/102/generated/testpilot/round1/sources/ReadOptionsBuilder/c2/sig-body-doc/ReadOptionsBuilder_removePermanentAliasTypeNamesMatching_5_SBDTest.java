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

        // Ensure a clean state
        aliasMap.clear();

        // Populate the map with known entries
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");

        // Verify initial population
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));

        // 1. Remove entries whose alias matches the pattern "Foo*"
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Foo*");
        assertFalse("Foo entry should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Bar entry should remain", aliasMap.containsKey("com.example.Bar"));
        assertTrue("Baz entry should remain", aliasMap.containsKey("org.test.Baz"));
        assertEquals(2, aliasMap.size());

        // 2. Remove entries whose alias matches the pattern "B?rAlias" (matches "BarAlias")
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("B?rAlias");
        assertFalse("Bar entry should have been removed", aliasMap.containsKey("com.example.Bar"));
        assertTrue("Baz entry should remain", aliasMap.containsKey("org.test.Baz"));
        assertEquals(1, aliasMap.size());

        // 3. Remove any remaining entries with a wildcard that matches everything
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
        assertTrue("All entries should have been removed", aliasMap.isEmpty());
    }
}
