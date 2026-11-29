package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Populate the map with known entries
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");

        // Invoke the method under test with a wildcard pattern
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Verify that matching entries have been removed
        assertFalse("Entry for com.example.Foo should be removed", aliasMap.containsKey("com.example.Foo"));
        assertFalse("Entry for com.example.Bar should be removed", aliasMap.containsKey("com.example.Bar"));

        // Verify that non‑matching entries remain untouched
        assertTrue("Entry for org.test.Baz should remain", aliasMap.containsKey("org.test.Baz"));
        assertEquals("Only one entry should remain after removal", 1, aliasMap.size());
    }
}
