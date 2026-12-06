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
        // Access the private static BASE_ALIAS_MAPPINGS field
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(null);

        // Preserve original state
        Map<String, String> original = new HashMap<>(aliasMap);
        try {
            // Add test entries
            aliasMap.put("com.example.Foo", "FooAlias");
            aliasMap.put("org.test.Bar", "BarAlias");

            // Verify entries are present before removal
            assertTrue(aliasMap.containsKey("com.example.Foo"));
            assertTrue(aliasMap.containsKey("org.test.Bar"));

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // The matching entry should be removed; the non‑matching entry should stay
            assertFalse("Alias for com.example.Foo should have been removed",
                    aliasMap.containsKey("com.example.Foo"));
            assertTrue("Alias for org.test.Bar should remain",
                    aliasMap.containsKey("org.test.Bar"));
        } finally {
            // Restore original map to avoid side‑effects for other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
