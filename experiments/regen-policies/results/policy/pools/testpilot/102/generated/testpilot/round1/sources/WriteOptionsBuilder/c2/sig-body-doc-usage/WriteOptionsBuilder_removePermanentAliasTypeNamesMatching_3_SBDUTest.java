package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal BASE_ALIAS_MAPPINGS map via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original content so the test does not affect other tests
        Map<String, String> original = new HashMap<>(aliasMap);
        try {
            // Set up known entries
            aliasMap.clear();
            aliasMap.put("com.example.Foo", "FooAlias");
            aliasMap.put("com.mycompany.Bar", "BarAlias");
            aliasMap.put("org.test.Baz", "BazAlias");

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

            // Verify that the matching entry was removed
            assertFalse("Entry for com.mycompany.Bar should have been removed",
                    aliasMap.containsKey("com.mycompany.Bar"));

            // Verify that non‑matching entries remain untouched
            assertTrue("Entry for com.example.Foo should remain",
                    aliasMap.containsKey("com.example.Foo"));
            assertTrue("Entry for org.test.Baz should remain",
                    aliasMap.containsKey("org.test.Baz"));
        } finally {
            // Restore the original map state
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
