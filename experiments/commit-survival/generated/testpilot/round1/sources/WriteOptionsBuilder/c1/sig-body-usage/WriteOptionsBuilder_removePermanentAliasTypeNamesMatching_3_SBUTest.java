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
            // Insert test entries
            baseAliasMap.put("com.mycompany.Foo", "aliasFoo");
            baseAliasMap.put("com.mycompany.Bar", "aliasBar");
            baseAliasMap.put("com.other.Baz", "aliasBaz");

            // Verify entries are present before removal
            assertTrue(baseAliasMap.containsKey("com.mycompany.Foo"));
            assertTrue(baseAliasMap.containsKey("com.mycompany.Bar"));
            assertTrue(baseAliasMap.containsKey("com.other.Baz"));

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // Keys matching the pattern should be removed
            assertFalse("com.mycompany.Foo should have been removed",
                    baseAliasMap.containsKey("com.mycompany.Foo"));
            assertFalse("com.mycompany.Bar should have been removed",
                    baseAliasMap.containsKey("com.mycompany.Bar"));

            // Keys not matching the pattern must remain untouched
            assertTrue("com.other.Baz should remain",
                    baseAliasMap.containsKey("com.other.Baz"));
        } finally {
            // Restore the original map state to avoid side‑effects for other tests
            baseAliasMap.clear();
            baseAliasMap.putAll(originalCopy);
        }
    }
}
