package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state
        aliasMap.clear();

        // Populate the map with entries whose values will be matched against the pattern
        aliasMap.put("key1", "com.mycompany.Foo");
        aliasMap.put("key2", "com.mycompany.Bar");
        aliasMap.put("key3", "org.other.Baz");
        aliasMap.put("key4", "com.mycompanyX.Qux"); // should NOT match "com.mycompany.*"

        // Verify initial size
        assertEquals(4, aliasMap.size());

        // Invoke the method under test with a wildcard pattern
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // After removal, only entries whose values did NOT match the pattern should remain
        assertFalse("Entry with value com.mycompany.Foo should have been removed", aliasMap.containsKey("key1"));
        assertFalse("Entry with value com.mycompany.Bar should have been removed", aliasMap.containsKey("key2"));
        assertTrue("Entry with value org.other.Baz should remain", aliasMap.containsKey("key3"));
        assertTrue("Entry with value com.mycompanyX.Qux should remain (does not match pattern)", aliasMap.containsKey("key4"));

        // Clean up for other tests
        aliasMap.clear();
    }
}
