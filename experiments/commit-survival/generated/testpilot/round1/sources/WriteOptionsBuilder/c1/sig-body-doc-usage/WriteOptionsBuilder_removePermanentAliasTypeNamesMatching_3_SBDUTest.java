package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Populate the map with a mixture of matching and non‑matching class names
        aliasMap.put("com.mycompany.Foo", "FooAlias");
        aliasMap.put("com.mycompany.bar.Baz", "BazAlias");
        aliasMap.put("org.other.Test", "TestAlias");
        aliasMap.put("com.mycompanyX.Y", "ShouldStay"); // similar prefix but should not match "*."

        // Verify initial state
        assertEquals(4, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.mycompany.Foo"));
        assertTrue(aliasMap.containsKey("com.mycompany.bar.Baz"));
        assertTrue(aliasMap.containsKey("org.other.Test"));
        assertTrue(aliasMap.containsKey("com.mycompanyX.Y"));

        // Invoke the method under test with a wildcard pattern
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // Keys that match the pattern should have been removed
        assertFalse(aliasMap.containsKey("com.mycompany.Foo"));
        assertFalse(aliasMap.containsKey("com.mycompany.bar.Baz"));

        // Keys that do not match should remain untouched
        assertTrue(aliasMap.containsKey("org.other.Test"));
        assertTrue(aliasMap.containsKey("com.mycompanyX.Y"));

        // The map size should reflect the removals
        assertEquals(2, aliasMap.size());
    }
}
