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
        // -----------------------------------------------------------------
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Keep a copy of the original content so we can restore it after the test.
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);

        try {
            // -------------------------------------------------------------
            // Populate the map with two entries: one that should be removed,
            // and one that should stay.
            // -------------------------------------------------------------
            baseAliasMap.put("com.example.TestClass", "alias1");
            baseAliasMap.put("org.other.OtherClass", "alias2");

            // Verify both entries are present before removal.
            assertTrue(baseAliasMap.containsKey("com.example.TestClass"));
            assertTrue(baseAliasMap.containsKey("org.other.OtherClass"));

            // -------------------------------------------------------------
            // Invoke the method under test with a pattern that matches the
            // first entry only.
            // -------------------------------------------------------------
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // -------------------------------------------------------------
            // Assertions: the matching entry must be gone, the non‑matching
            // entry must remain.
            // -------------------------------------------------------------
            assertFalse("Entry matching the pattern should be removed",
                    baseAliasMap.containsKey("com.example.TestClass"));
            assertTrue("Entry not matching the pattern must stay",
                    baseAliasMap.containsKey("org.other.OtherClass"));
        } finally {
            // -------------------------------------------------------------
            // Restore the original map content to avoid side effects for
            // other tests that might run in the same JVM.
            // -------------------------------------------------------------
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
