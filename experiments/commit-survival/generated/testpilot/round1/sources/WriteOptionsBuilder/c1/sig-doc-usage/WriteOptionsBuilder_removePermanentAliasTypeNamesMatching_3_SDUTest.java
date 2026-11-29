package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static PERMANENT_ALIAS_MAP from WriteOptionsBuilder
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_MAP");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original state so we don't affect other tests
        Map<String, String> original = new HashMap<>(aliasMap);
        try {
            // -----------------------------------------------------------------
            // 2. Populate the map with known entries
            // -----------------------------------------------------------------
            aliasMap.put("com.mycompany.Foo", "FooAlias");
            aliasMap.put("com.mycompany.sub.Bar", "BarAlias");
            aliasMap.put("org.other.Baz", "BazAlias"); // should stay untouched

            // Verify they are present before removal
            assertTrue(aliasMap.containsKey("com.mycompany.Foo"));
            assertTrue(aliasMap.containsKey("com.mycompany.sub.Bar"));
            assertTrue(aliasMap.containsKey("org.other.Baz"));

            // -----------------------------------------------------------------
            // 3. Invoke the method under test
            // -----------------------------------------------------------------
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // -----------------------------------------------------------------
            // 4. Assert that matching entries have been removed
            // -----------------------------------------------------------------
            assertFalse("Entry matching pattern should be removed",
                    aliasMap.containsKey("com.mycompany.Foo"));
            assertFalse("Entry matching pattern should be removed",
                    aliasMap.containsKey("com.mycompany.sub.Bar"));

            // -----------------------------------------------------------------
            // 5. Assert that non‑matching entries remain untouched
            // -----------------------------------------------------------------
            assertTrue("Non‑matching entry must remain",
                    aliasMap.containsKey("org.other.Baz"));
            assertEquals("BazAlias", aliasMap.get("org.other.Baz"));
        } finally {
            // -----------------------------------------------------------------
            // 6. Restore original map contents to avoid side effects
            // -----------------------------------------------------------------
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
