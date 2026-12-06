package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content to restore after test
        Map<String, String> original = new HashMap<>(baseAliasMap);

        try {
            // Clear any existing entries and set up known test data
            baseAliasMap.clear();
            baseAliasMap.put("FooAlias", "com.example.Foo");
            baseAliasMap.put("BarAlias", "org.test.Bar");
            baseAliasMap.put("BazAlias", "com.example.sub.Baz");

            // Verify initial state
            assertEquals(3, baseAliasMap.size());
            assertTrue(baseAliasMap.containsValue("com.example.Foo"));
            assertTrue(baseAliasMap.containsValue("org.test.Bar"));
            assertTrue(baseAliasMap.containsValue("com.example.sub.Baz"));

            // Remove all alias mappings whose class name matches the pattern "com.example.*"
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // After removal, only the entry with value "org.test.Bar" should remain
            assertEquals(1, baseAliasMap.size());
            assertTrue(baseAliasMap.containsKey("BarAlias"));
            assertEquals("org.test.Bar", baseAliasMap.get("BarAlias"));
        } finally {
            // Restore original map contents to avoid side‑effects on other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
