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
        // -----------------------------------------------------------------
        // 1. Obtain the private static BASE_ALIAS_MAPPINGS field via reflection.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // -----------------------------------------------------------------
        // 2. Preserve original content so we can restore it after the test.
        // -----------------------------------------------------------------
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);

        try {
            // -----------------------------------------------------------------
            // 3. Insert two test entries: one that should match the pattern,
            //    another that should NOT match.
            // -----------------------------------------------------------------
            String matchingKey   = "com.example.TestClass";
            String nonMatchingKey = "org.other.Unrelated";

            baseAliasMap.put(matchingKey, "alias1");
            baseAliasMap.put(nonMatchingKey, "alias2");

            // Verify they are present before removal.
            assertTrue("Pre‑condition: matching key must be present", baseAliasMap.containsKey(matchingKey));
            assertTrue("Pre‑condition: non‑matching key must be present", baseAliasMap.containsKey(nonMatchingKey));

            // -----------------------------------------------------------------
            // 4. Invoke the method under test with a wildcard that matches only
            //    the first key.
            // -----------------------------------------------------------------
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // -----------------------------------------------------------------
            // 5. Assert that the matching entry has been removed and the other
            //    entry remains untouched.
            // -----------------------------------------------------------------
            assertFalse("The matching key should have been removed", baseAliasMap.containsKey(matchingKey));
            assertTrue("The non‑matching key must remain", baseAliasMap.containsKey(nonMatchingKey));
        } finally {
            // -----------------------------------------------------------------
            // 6. Restore the original map content to avoid side‑effects for other
            //    tests that might run in the same JVM.
            // -----------------------------------------------------------------
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
