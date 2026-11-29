package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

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

        // Populate the map with known entries
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");
        aliasMap.put("com.example.Foobar", "FoobarAlias");

        // Verify initial state
        assertEquals(4, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
        assertTrue(aliasMap.containsKey("com.example.Foobar"));

        // Invoke the method under test with a wildcard pattern that matches only com.example.* classes
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // After removal, only the entry that does not match the pattern should remain
        assertEquals(1, aliasMap.size());
        assertFalse(aliasMap.containsKey("com.example.Foo"));
        assertFalse(aliasMap.containsKey("com.example.Bar"));
        assertFalse(aliasMap.containsKey("com.example.Foobar"));
        assertTrue(aliasMap.containsKey("org.test.Baz"));
    }
}
