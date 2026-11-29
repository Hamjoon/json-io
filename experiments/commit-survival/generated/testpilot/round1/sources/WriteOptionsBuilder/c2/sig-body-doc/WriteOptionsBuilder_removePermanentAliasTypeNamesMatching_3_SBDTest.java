package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field baseAliasField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) baseAliasField.get(null);

        // Preserve original content so we can restore it after the test
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // Insert test data
            baseAliasMap.put("com.example.Foo", "F");
            baseAliasMap.put("com.example.Bar", "B");
            baseAliasMap.put("org.sample.Foobar", "FB");

            // Verify that the entries are present before removal
            assertTrue(baseAliasMap.containsKey("com.example.Foo"));
            assertTrue(baseAliasMap.containsKey("com.example.Bar"));
            assertTrue(baseAliasMap.containsKey("org.sample.Foobar"));

            // Remove aliases whose class name matches the pattern "com.example.F*"
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.F*");

            // The matching entry should be gone
            assertFalse("Alias for com.example.Foo should have been removed",
                    baseAliasMap.containsKey("com.example.Foo"));

            // Non‑matching entries must remain untouched
            assertTrue("Alias for com.example.Bar should remain",
                    baseAliasMap.containsKey("com.example.Bar"));
            assertTrue("Alias for org.sample.Foobar should remain",
                    baseAliasMap.containsKey("org.sample.Foobar"));
        } finally {
            // Restore the original map state to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
