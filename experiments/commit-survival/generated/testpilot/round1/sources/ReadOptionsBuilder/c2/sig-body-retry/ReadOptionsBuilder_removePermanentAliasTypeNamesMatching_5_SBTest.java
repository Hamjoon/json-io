package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the static method {@code ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(String)}.
 * The test injects a known set of alias mappings into the internal {@code BASE_ALIAS_MAPPINGS}
 * map, invokes the method with a regular‑expression pattern and verifies that only the expected
 * entries are removed.
 *
 * NOTE: {@code removePermanentAliasTypeNamesMatching} expects a regular‑expression, not a
 * simple wildcard.  Therefore the pattern must escape the literal dots and use {@code .*}
 * to match the remainder of the class name.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the private static BASE_ALIAS_MAPPINGS field via reflection.
        // --------------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // --------------------------------------------------------------------
        // 2. Preserve the original content so we can restore it after the test.
        // --------------------------------------------------------------------
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // ----------------------------------------------------------------
            // 3. Populate the map with a deterministic set of entries.
            // ----------------------------------------------------------------
            baseAliasMap.clear();
            baseAliasMap.put("com.example.Foo", "FooAlias");
            baseAliasMap.put("com.example.Baz", "BazAlias");
            baseAliasMap.put("org.test.Bar",   "BarAlias");
            baseAliasMap.put("net.sample.Qux","QuxAlias");

            // ----------------------------------------------------------------
            // 4. Invoke the method under test with a regex pattern that matches the
            //    desired keys.  Dots must be escaped because they are regex meta‑chars.
            // ----------------------------------------------------------------
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

            // ----------------------------------------------------------------
            // 5. Verify that only the matching keys have been removed.
            // ----------------------------------------------------------------
            assertEquals("Only two entries should remain after removal", 2, baseAliasMap.size());
            assertFalse("com.example.Foo should have been removed", baseAliasMap.containsKey("com.example.Foo"));
            assertFalse("com.example.Baz should have been removed", baseAliasMap.containsKey("com.example.Baz"));
            assertTrue("org.test.Bar should remain", baseAliasMap.containsKey("org.test.Bar"));
            assertTrue("net.sample.Qux should remain", baseAliasMap.containsKey("net.sample.Qux"));
        } finally {
            // ----------------------------------------------------------------
            // 6. Restore the original map content to avoid side‑effects for other tests.
            // ----------------------------------------------------------------
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
