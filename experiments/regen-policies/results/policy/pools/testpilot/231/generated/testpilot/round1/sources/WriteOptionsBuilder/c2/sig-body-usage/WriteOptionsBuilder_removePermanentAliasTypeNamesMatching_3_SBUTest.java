package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);
        try {
            // Ensure a clean slate for the test
            baseAliasMap.clear();

            // Add entries: one that matches the pattern and one that does not
            String matchingKey = "com.mycompany.TestClass";
            String nonMatchingKey = "org.other.Class";
            baseAliasMap.put(matchingKey, "alias1");
            baseAliasMap.put(nonMatchingKey, "alias2");

            // Verify both entries are present before removal
            assertTrue("Pre‑condition: matching key must be present", baseAliasMap.containsKey(matchingKey));
            assertTrue("Pre‑condition: non‑matching key must be present", baseAliasMap.containsKey(nonMatchingKey));

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // The matching entry should have been removed
            assertFalse("Matching key should be removed", baseAliasMap.containsKey(matchingKey));

            // The non‑matching entry must remain untouched
            assertTrue("Non‑matching key must remain", baseAliasMap.containsKey(nonMatchingKey));
        } finally {
            // Restore the original map contents to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
