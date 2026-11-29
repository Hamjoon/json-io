package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static BASE_ALIAS_MAPPINGS field via reflection.
        // -----------------------------------------------------------------
        Field baseAliasField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) baseAliasField.get(null);

        // -----------------------------------------------------------------
        // 2. Preserve the original content so we can restore it after the test.
        // -----------------------------------------------------------------
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);
        try {
            // -----------------------------------------------------------------
            // 3. Populate the map with deterministic test data.
            // -----------------------------------------------------------------
            baseAliasMap.clear();
            baseAliasMap.put("com.example.Foo", "FooAlias");
            baseAliasMap.put("com.example.Bar", "BarAlias");
            baseAliasMap.put("org.test.Baz", "BazAlias");

            // -----------------------------------------------------------------
            // 4. Invoke the method under test with a pattern that should match only
            //    the alias "BarAlias". The pattern uses the wildcard syntax described
            //    in the Javadoc: '*' matches any sequence of characters.
            // -----------------------------------------------------------------
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Bar*");

            // -----------------------------------------------------------------
            // 5. Verify that only the matching entry was removed.
            // -----------------------------------------------------------------
            assertEquals("Map should contain exactly two entries after removal", 2, baseAliasMap.size());
            assertTrue("Foo entry must remain", baseAliasMap.containsKey("com.example.Foo"));
            assertTrue("Baz entry must remain", baseAliasMap.containsKey("org.test.Baz"));
            assertFalse("Bar entry must have been removed", baseAliasMap.containsKey("com.example.Bar"));
            assertEquals("FooAlias must be unchanged", "FooAlias", baseAliasMap.get("com.example.Foo"));
            assertEquals("BazAlias must be unchanged", "BazAlias", baseAliasMap.get("org.test.Baz"));
        } finally {
            // -----------------------------------------------------------------
            // 6. Restore the original map content to avoid side‑effects for other tests.
            // -----------------------------------------------------------------
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
