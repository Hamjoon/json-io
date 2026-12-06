package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field baseAliasField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) baseAliasField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> original = new HashMap<>(baseAliasMap);

        try {
            // Insert test data: one that matches the pattern and one that does not
            baseAliasMap.put("testAlias", "com.example.TestClass");
            baseAliasMap.put("otherAlias", "org.other.OtherClass");

            // Verify both entries are present before removal
            assertTrue("Pre‑condition: matching entry must exist", baseAliasMap.containsKey("testAlias"));
            assertTrue("Pre‑condition: non‑matching entry must exist", baseAliasMap.containsKey("otherAlias"));

            // Invoke the method under test
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // The matching entry should have been removed
            assertFalse("Matching alias should be removed", baseAliasMap.containsKey("testAlias"));
            // The non‑matching entry should remain untouched
            assertTrue("Non‑matching alias should remain", baseAliasMap.containsKey("otherAlias"));
        } finally {
            // Restore the original map state to avoid side effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
