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
        // Obtain the private static BASE_ALIAS_MAPPINGS field from ReadOptionsBuilder
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseMap = (Map<String, String>) field.get(null);

        // Preserve the original contents so the test does not affect other tests
        Map<String, String> original = new HashMap<>(baseMap);
        try {
            // Insert test data: one that matches the pattern and one that does not
            baseMap.put("testAlias", "com.example.TestClass");
            baseMap.put("otherAlias", "org.other.OtherClass");

            // Execute the method under test
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that the matching entry has been removed
            assertFalse("Alias with value com.example.TestClass should be removed",
                    baseMap.containsValue("com.example.TestClass"));

            // Verify that the non‑matching entry is still present
            assertTrue("Alias with value org.other.OtherClass should remain",
                    baseMap.containsValue("org.other.OtherClass"));
        } finally {
            // Restore the original map contents
            baseMap.clear();
            baseMap.putAll(original);
        }
    }
}
