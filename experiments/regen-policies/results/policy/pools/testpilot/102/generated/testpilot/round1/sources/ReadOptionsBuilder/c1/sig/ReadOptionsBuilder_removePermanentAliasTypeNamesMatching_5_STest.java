package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static PERMANENT_ALIAS_TYPE_NAMES map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> permanentMap = (Map<String, String>) mapField.get(null);

        // Preserve original state so we can restore it after the test
        Map<String, String> original = new HashMap<>(permanentMap);
        try {
            // Start from a clean slate
            permanentMap.clear();

            // Add two permanent aliases
            ReadOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
            ReadOptionsBuilder.addPermanentAliasTypeName("org.other.Bar", "BarAlias");

            // Verify both entries are present
            assertTrue(permanentMap.containsKey("com.example.Foo"));
            assertTrue(permanentMap.containsKey("org.other.Bar"));
            assertEquals("FooAlias", permanentMap.get("com.example.Foo"));
            assertEquals("BarAlias", permanentMap.get("org.other.Bar"));

            // Remove aliases whose class name matches the pattern for com.example package
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

            // The com.example.Foo entry should be gone, org.other.Bar should remain
            assertFalse(permanentMap.containsKey("com.example.Foo"));
            assertTrue(permanentMap.containsKey("org.other.Bar"));
            assertEquals("BarAlias", permanentMap.get("org.other.Bar"));

            // Attempt to remove with a pattern that matches nothing
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("does.not.exist.*");

            // The remaining entry should still be present
            assertTrue(permanentMap.containsKey("org.other.Bar"));
            assertEquals("BarAlias", permanentMap.get("org.other.Bar"));
        } finally {
            // Restore the original map contents to avoid side‑effects for other tests
            permanentMap.clear();
            permanentMap.putAll(original);
        }
    }
}
