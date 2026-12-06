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
        // Access the private static BASE_ALIAS_MAPPINGS field
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) field.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> originalCopy = new HashMap<>(baseAliasMap);
        try {
            // Insert a matching alias and a non‑matching alias
            baseAliasMap.put("testAliasMatch", "com.mycompany.TestClass");
            baseAliasMap.put("testAliasNoMatch", "org.other.OtherClass");

            // Verify they are present before removal
            assertTrue(baseAliasMap.containsKey("testAliasMatch"));
            assertTrue(baseAliasMap.containsKey("testAliasNoMatch"));

            // Invoke the method under test
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // The matching entry should be removed
            assertFalse("Matching alias should be removed",
                    baseAliasMap.containsKey("testAliasMatch"));
            // The non‑matching entry should remain untouched
            assertTrue("Non‑matching alias should remain",
                    baseAliasMap.containsKey("testAliasNoMatch"));
        } finally {
            // Restore the original map state to avoid side effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
