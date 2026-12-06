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

        // Populate the map with two entries:
        //  - One whose value (the class name) matches the pattern "com.example.*"
        //  - One whose value does NOT match the pattern
        aliasMap.put("FooAlias", "com.example.Foo");
        aliasMap.put("BarAlias", "org.other.Bar");

        // Verify initial state
        assertEquals(2, aliasMap.size());
        assertTrue(aliasMap.containsKey("FooAlias"));
        assertTrue(aliasMap.containsKey("BarAlias"));

        // Invoke the method under test
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // After removal, only the non‑matching entry should remain
        assertEquals(1, aliasMap.size());
        assertFalse("Entry with matching class name should have been removed", aliasMap.containsKey("FooAlias"));
        assertTrue("Entry with non‑matching class name should remain", aliasMap.containsKey("BarAlias"));
        assertEquals("org.other.Bar", aliasMap.get("BarAlias"));
    }
}
