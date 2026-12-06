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

        // Ensure a clean state
        aliasMap.clear();

        // Populate the map with several entries.
        // The value (alias) is crafted so that the pattern will match only one of them.
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.mycompany.Bar", "com.mycompany.BarAlias"); // should be removed
        aliasMap.put("org.test.Baz", "BazAlias");

        // Verify initial state
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.mycompany.Bar"));
        assertTrue(aliasMap.containsValue("com.mycompany.BarAlias"));

        // Invoke the method under test
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // After removal, the entry whose alias matches the pattern must be gone,
        // while the other entries must remain untouched.
        assertEquals(2, aliasMap.size());
        assertFalse("Entry with alias matching pattern should be removed",
                aliasMap.containsKey("com.mycompany.Bar"));
        assertFalse("Alias value matching pattern should be removed",
                aliasMap.containsValue("com.mycompany.BarAlias"));

        // The other entries should still be present
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsValue("FooAlias"));
        assertTrue(aliasMap.containsValue("BazAlias"));
    }
}
