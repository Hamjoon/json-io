package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state
        aliasMap.clear();

        // Populate the map with known entries (key -> alias value)
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("org.test.Bar", "BarAlias");
        aliasMap.put("com.example.Baz", "BazAlias");

        // Verify initial state
        assertEquals("Map should contain three entries before removal", 3, aliasMap.size());
        assertTrue(aliasMap.containsValue("FooAlias"));
        assertTrue(aliasMap.containsValue("BarAlias"));
        assertTrue(aliasMap.containsValue("BazAlias"));

        // Remove aliases matching the wildcard pattern "Foo*"
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Foo*");

        // After removal, only the entry with value "FooAlias" should be gone
        assertEquals("Map should contain two entries after removal", 2, aliasMap.size());
        assertFalse("FooAlias should have been removed", aliasMap.containsValue("FooAlias"));
        assertTrue("BarAlias should remain", aliasMap.containsValue("BarAlias"));
        assertTrue("BazAlias should remain", aliasMap.containsValue("BazAlias"));

        // Now remove all remaining aliases using a broader pattern "*Alias"
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*Alias");

        // All entries should be removed
        assertTrue("All aliases should be removed", aliasMap.isEmpty());
    }
}
