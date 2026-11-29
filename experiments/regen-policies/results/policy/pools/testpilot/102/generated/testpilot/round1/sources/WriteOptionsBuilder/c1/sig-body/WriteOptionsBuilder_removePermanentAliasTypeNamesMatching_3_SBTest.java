package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve the original content so we can restore it after the test
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // Start with a clean map
            baseAliasMap.clear();

            // Populate the map with known entries
            WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
            WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Bar", "BarAlias");
            WriteOptionsBuilder.addPermanentAliasTypeName("org.other.Baz", "BazAlias");

            // Verify that the entries were added
            assertEquals(3, baseAliasMap.size());
            assertTrue(baseAliasMap.containsKey("com.example.Foo"));
            assertTrue(baseAliasMap.containsKey("com.example.Bar"));
            assertTrue(baseAliasMap.containsKey("org.other.Baz"));

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that only the matching keys were removed
            assertFalse(baseAliasMap.containsKey("com.example.Foo"));
            assertFalse(baseAliasMap.containsKey("com.example.Bar"));
            assertTrue(baseAliasMap.containsKey("org.other.Baz"));
            assertEquals(1, baseAliasMap.size());
        } finally {
            // Restore the original map contents to avoid side‑effects on other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
