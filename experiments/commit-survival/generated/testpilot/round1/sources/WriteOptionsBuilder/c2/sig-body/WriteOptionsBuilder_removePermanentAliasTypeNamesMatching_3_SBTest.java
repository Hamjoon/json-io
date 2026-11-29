package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field baseAliasField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseAliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) baseAliasField.get(null);

        // Ensure a clean state before the test
        baseAliasMap.clear();

        // Populate the map with known entries
        baseAliasMap.put("com.example.Foo", "FooAlias");
        baseAliasMap.put("org.test.Bar", "BarAlias");
        baseAliasMap.put("com.example.sub.FooBar", "FooBarAlias");

        // Invoke the method under test with a wildcard pattern
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // Verify that entries matching the pattern have been removed
        assertFalse("Key com.example.Foo should have been removed",
                baseAliasMap.containsKey("com.example.Foo"));
        assertFalse("Key com.example.sub.FooBar should have been removed",
                baseAliasMap.containsKey("com.example.sub.FooBar"));

        // Verify that non‑matching entries remain untouched
        assertTrue("Key org.test.Bar should remain",
                baseAliasMap.containsKey("org.test.Bar"));
        assertEquals("BarAlias", baseAliasMap.get("org.test.Bar"));

        // Clean up for any subsequent tests
        baseAliasMap.clear();
    }
}
