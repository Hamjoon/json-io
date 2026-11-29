package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal permanent‑alias map via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state
        aliasMap.clear();

        // Populate the map with entries that should be removed and one that should stay
        aliasMap.put("com.mycompany.Foo", "FooAlias");
        aliasMap.put("com.mycompany.bar.Baz", "BazAlias");
        aliasMap.put("org.other.Other", "OtherAlias");

        // Execute the method under test
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // Verify that matching entries have been removed
        assertFalse("Alias for com.mycompany.Foo should be removed", aliasMap.containsKey("com.mycompany.Foo"));
        assertFalse("Alias for com.mycompany.bar.Baz should be removed", aliasMap.containsKey("com.mycompany.bar.Baz"));

        // Verify that non‑matching entries remain untouched
        assertTrue("Alias for org.other.Other should remain", aliasMap.containsKey("org.other.Other"));
        assertEquals("Only one entry should remain in the map", 1, aliasMap.size());
    }
}
