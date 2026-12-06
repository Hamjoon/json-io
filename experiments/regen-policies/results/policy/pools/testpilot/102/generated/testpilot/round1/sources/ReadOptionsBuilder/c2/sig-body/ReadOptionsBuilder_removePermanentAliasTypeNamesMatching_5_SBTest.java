package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original contents to restore after test
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // Clear and set up test data
            baseAliasMap.clear();
            baseAliasMap.put("com.example.Foo", "FooAlias");
            baseAliasMap.put("org.test.Bar", "BarAlias");
            baseAliasMap.put("com.example.Baz", "BazAlias");

            // Invoke the method under test with a wildcard that matches only FooAlias
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Foo*");

            // Verify that only the entry with value "FooAlias" was removed
            assertEquals("Map should contain exactly two entries after removal", 2, baseAliasMap.size());
            assertFalse("Map should not contain the entry with value FooAlias",
                    baseAliasMap.containsValue("FooAlias"));
            assertTrue("Map should still contain BarAlias",
                    baseAliasMap.containsValue("BarAlias"));
            assertTrue("Map should still contain BazAlias",
                    baseAliasMap.containsValue("BazAlias"));
        } finally {
            // Restore original map contents to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
