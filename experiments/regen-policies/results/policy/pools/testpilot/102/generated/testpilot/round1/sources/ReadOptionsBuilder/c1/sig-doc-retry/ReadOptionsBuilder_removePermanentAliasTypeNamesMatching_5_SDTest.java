package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Unique class names for the test – unlikely to clash with any existing aliases
        final String fooClass = "com.example.FooTestClass";
        final String fooAlias = "FooAlias";
        final String barClass = "com.example.BarTestClass";
        final String barAlias = "BarAlias";

        // Ensure a clean state for these keys (remove them if they already exist)
        try {
            // Add two permanent alias entries directly into the internal map
            Map<String, String> aliasMap = getPermanentAliasMap();
            aliasMap.put(fooClass, fooAlias);
            aliasMap.put(barClass, barAlias);

            // Verify they are present before removal
            aliasMap = getPermanentAliasMap();
            assertTrue("Foo entry should exist before removal", aliasMap.containsKey(fooClass));
            assertTrue("Bar entry should exist before removal", aliasMap.containsKey(barClass));

            // Invoke the method under test – remove only the Foo entry
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.Foo*");

            // Re‑fetch the map after removal
            aliasMap = getPermanentAliasMap();

            // Foo should be gone, Bar must remain untouched
            assertFalse("Foo entry should have been removed", aliasMap.containsKey(fooClass));
            assertTrue("Bar entry should remain", aliasMap.containsKey(barClass));
            assertEquals("Bar alias must be unchanged", barAlias, aliasMap.get(barClass));
        } finally {
            // Clean up – make sure the test does not leave any permanent aliases behind
            try {
                ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*TestClass");
            } catch (Exception ignored) {
                // ignore any cleanup failures
            }
        }
    }

    /**
     * Helper that uses reflection to obtain the internal permanent‑alias map from {@link MetaUtils}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getPermanentAliasMap() throws Exception {
        Field field = MetaUtils.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        field.setAccessible(true);
        return (Map<String, String>) field.get(null);
    }
}
