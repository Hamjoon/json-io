package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDTest {

    @SuppressWarnings("unchecked")
    private static Map<String, String> getBaseAliasMappings() throws Exception {
        // The field is package‑private in the library; use reflection to obtain it.
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        f.setAccessible(true);
        return (Map<String, String>) f.get(null);
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – make sure the alias map is empty and then add known entries.
        // --------------------------------------------------------------------
        Map<String, String> aliasMap = getBaseAliasMappings();
        aliasMap.clear();

        // Directly insert the permanent alias mappings (the public helper does not exist).
        aliasMap.put("com.example.Foo", "F");
        aliasMap.put("com.example.Bar", "B");

        // Verify the map contains both entries before removal.
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));

        // --------------------------------------------------------------------
        // Act – remove aliases whose class name matches the pattern.
        // --------------------------------------------------------------------
        // Pattern "com.example.F*" should match only the Foo entry.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.F*");

        // --------------------------------------------------------------------
        // Assert – only the Bar entry should remain.
        // --------------------------------------------------------------------
        assertFalse("Foo alias should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Bar alias should remain", aliasMap.containsKey("com.example.Bar"));
        assertEquals("B", aliasMap.get("com.example.Bar"));
    }
}
