package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SUTest {

    /** Simple POJO used as a dummy type for the alias test. */
    public static class Dummy {
        public int value;
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static map that holds the permanent alias → type
        // mappings.  The field name in json‑io is "permanentAliasTypeNames".
        // -----------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) mapField.get(null);

        // Ensure a clean start – other tests (or previous runs) might have left data.
        aliasMap.clear();

        // --------------------------------------------------------------
        // 1. Register a permanent alias for the Dummy class.
        //    The library does not expose a public static method for this in
        //    the current version, so we add the entry directly to the map.
        // --------------------------------------------------------------
        aliasMap.put("my.test.Alias", Dummy.class);
        assertTrue("Alias should be present after addition", aliasMap.containsKey("my.test.Alias"));

        // --------------------------------------------------------------
        // 2. Remove aliases that match the supplied pattern.
        //    The pattern uses the same wildcard syntax as the library
        //    (e.g., \"my.test.*\" matches any alias that starts with that prefix).
        // --------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("my.test.*");

        // --------------------------------------------------------------
        // 3. Verify that the previously added alias has been removed.
        // --------------------------------------------------------------
        assertFalse("Alias should be removed after pattern match", aliasMap.containsKey("my.test.Alias"));
    }
}
