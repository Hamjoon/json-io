package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Access the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // Preserve original state to avoid side‑effects on other tests
        Map<String, String> original = new HashMap<>(baseAliasMap);
        try {
            // Set up a known state
            baseAliasMap.clear();
            baseAliasMap.put("FooAlias", "com.example.Foo");
            baseAliasMap.put("BarAlias", "com.example.Bar");
            baseAliasMap.put("BazAlias", "org.test.Baz");
            baseAliasMap.put("QuxAlias", "com.example.sub.Qux");

            // Invoke the method under test with a wildcard pattern
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that only entries whose class names match the pattern were removed
            assertFalse("FooAlias should have been removed", baseAliasMap.containsKey("FooAlias"));
            assertFalse("BarAlias should have been removed", baseAliasMap.containsKey("BarAlias"));
            assertFalse("QuxAlias should have been removed", baseAliasMap.containsKey("QuxAlias"));
            assertTrue("BazAlias should remain", baseAliasMap.containsKey("BazAlias"));
            assertEquals("Remaining entry should be org.test.Baz",
                         "org.test.Baz", baseAliasMap.get("BazAlias"));
        } finally {
            // Restore the original map contents
            baseAliasMap.clear();
            baseAliasMap.putAll(original);
        }
    }
}
