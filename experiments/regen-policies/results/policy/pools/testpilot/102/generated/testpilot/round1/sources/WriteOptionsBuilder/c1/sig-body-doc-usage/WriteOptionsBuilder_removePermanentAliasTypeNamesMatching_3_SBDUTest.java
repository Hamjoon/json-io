package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal BASE_ALIAS_MAPPINGS map via reflection.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content so we can restore it after the test.
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // Populate the map with known entries.
            baseAliasMap.clear();
            baseAliasMap.put("com.mycompany.Foo", "FooAlias");
            baseAliasMap.put("com.mycompany.bar.Baz", "BazAlias");
            baseAliasMap.put("org.other.Class", "OtherAlias");

            // Execute the method under test.
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // Verify that matching keys have been removed.
            assertFalse("Key com.mycompany.Foo should have been removed",
                    baseAliasMap.containsKey("com.mycompany.Foo"));
            assertFalse("Key com.mycompany.bar.Baz should have been removed",
                    baseAliasMap.containsKey("com.mycompany.bar.Baz"));

            // Verify that non‑matching keys remain untouched.
            assertTrue("Key org.other.Class should remain",
                    baseAliasMap.containsKey("org.other.Class"));
            assertEquals("Alias for org.other.Class should be unchanged",
                    "OtherAlias", baseAliasMap.get("org.other.Class"));
        } finally {
            // Restore the original map state to avoid side‑effects for other tests.
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
