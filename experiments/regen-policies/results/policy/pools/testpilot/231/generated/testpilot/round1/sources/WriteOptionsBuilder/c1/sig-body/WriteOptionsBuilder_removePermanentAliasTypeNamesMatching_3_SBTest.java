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
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseMap = (Map<String, String>) mapField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> originalCopy = new HashMap<>(baseMap);

        try {
            // Insert test entries
            baseMap.put("com.example.TestClass", "TestAlias");
            baseMap.put("org.other.OtherClass", "OtherAlias");

            // Verify entries are present before removal
            assertTrue(baseMap.containsKey("com.example.TestClass"));
            assertTrue(baseMap.containsKey("org.other.OtherClass"));

            // Invoke the method under test with a wildcard pattern that matches only the first entry
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // The matching entry should be removed
            assertFalse("Entry matching pattern should be removed",
                    baseMap.containsKey("com.example.TestClass"));

            // The non‑matching entry must remain untouched
            assertTrue("Entry not matching pattern must stay",
                    baseMap.containsKey("org.other.OtherClass"));
        } finally {
            // Restore the original map state to avoid side effects for other tests
            baseMap.clear();
            baseMap.putAll(originalCopy);
        }
    }
}
