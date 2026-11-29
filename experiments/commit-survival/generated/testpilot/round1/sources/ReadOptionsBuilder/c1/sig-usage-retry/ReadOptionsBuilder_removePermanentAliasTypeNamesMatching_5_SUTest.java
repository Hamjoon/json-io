package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that holds the permanent alias
        //    type names.  In the current json‑io version the map lives in
        //    JsonReader and is named "PERMANENT_ALIAS_TYPE_NAMES".
        // -----------------------------------------------------------------
        Field mapField = JsonReader.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // -----------------------------------------------------------------
        // 2. Populate the map with two entries – one that matches the pattern
        //    we will later remove and one that does not.
        // -----------------------------------------------------------------
        aliasMap.clear(); // ensure a clean state
        aliasMap.put("com.mycompany.Foo", "Foo");
        aliasMap.put("org.other.Bar", "Bar");

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // -----------------------------------------------------------------
        // 4. Verify that the matching entry has been removed while the
        //    non‑matching entry remains.
        // -----------------------------------------------------------------
        assertFalse("Alias for com.mycompany.Foo should have been removed",
                aliasMap.containsKey("com.mycompany.Foo"));
        assertTrue("Alias for org.other.Bar should remain untouched",
                aliasMap.containsKey("org.other.Bar"));
    }
}
