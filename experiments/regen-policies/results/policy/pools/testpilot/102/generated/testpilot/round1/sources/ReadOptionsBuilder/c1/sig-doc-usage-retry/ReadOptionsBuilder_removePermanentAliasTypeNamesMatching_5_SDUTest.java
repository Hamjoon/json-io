package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Locate the internal permanent‑alias map inside ReadOptionsBuilder.
        // The json‑io library stores this map in a static field (usually
        // named PERMANENT_ALIAS_MAP or permanentAliasMap).  We use reflection
        // to obtain it so the test does not depend on the exact public API.
        // -----------------------------------------------------------------
        Field aliasMapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent alias map field in ReadOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(null);

        // Ensure a clean state before we start.
        aliasMap.clear();

        // -----------------------------------------------------------------
        // Populate the map with a few entries.  Two of them share the same
        // package prefix and one is from a different package.
        // -----------------------------------------------------------------
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.other.Baz", "BazAlias");

        // Verify the map contains the three entries we just added.
        assertEquals(3, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.example.Foo"));
        assertTrue(aliasMap.containsKey("com.example.Bar"));
        assertTrue(aliasMap.containsKey("org.other.Baz"));

        // -----------------------------------------------------------------
        // Invoke the method under test.  The pattern must be a valid Java
        // regular expression.  To match any class name that starts with "Foo"
        // in the package "com.example", we use "com\\.example\\.F.*".
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\.F.*");

        // -----------------------------------------------------------------
        // Validate the result: the Foo entry must be gone, the others must
        // remain untouched.
        // -----------------------------------------------------------------
        assertEquals(2, aliasMap.size());
        assertFalse("Alias for com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Alias for com.example.Bar should remain", aliasMap.containsKey("com.example.Bar"));
        assertTrue("Alias for org.other.Baz should remain", aliasMap.containsKey("org.other.Baz"));
    }
}
