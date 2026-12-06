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
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) field.get(null);

        // Preserve original contents so we can restore them after the test
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);

        try {
            // Insert a known entry that should be removed by the pattern
            String testKey = "testKey";
            String testValue = "com.test.MyClass";
            baseAliasMap.put(testKey, testValue);

            // Verify the entry is present before removal
            assertTrue("Test entry must be present before removal", baseAliasMap.containsKey(testKey));
            assertEquals("Test entry must have the expected value before removal", testValue, baseAliasMap.get(testKey));

            // Invoke the method under test with a pattern that matches the test value
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.test.*");

            // The entry should now be removed
            assertFalse("Test entry should have been removed", baseAliasMap.containsKey(testKey));
            assertFalse("Map values should no longer contain the test value", baseAliasMap.values().contains(testValue));

            // Ensure that entries not matching the pattern are untouched
            // (use one entry from the original copy as a sentinel)
            if (!originalCopy.isEmpty()) {
                Map.Entry<String, String> sentinel = originalCopy.entrySet().iterator().next();
                assertTrue("Non‑matching entry must still be present", baseAliasMap.containsKey(sentinel.getKey()));
                assertEquals("Non‑matching entry must retain its original value", sentinel.getValue(), baseAliasMap.get(sentinel.getKey()));
            }
        } finally {
            // Restore the original map contents to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
