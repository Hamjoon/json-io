package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static cache that holds the permanent alias map
        // -----------------------------------------------------------------
        Field cacheField = WriteOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasCache = (Map<String, String>) cacheField.get(null);
        // Ensure a clean start for the test
        aliasCache.clear();

        // --------------------------------------------------------------
        // 1. Add a permanent alias and verify it is present in the cache
        // --------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        assertTrue("Alias for com.example.Foo should be present", aliasCache.containsKey("com.example.Foo"));
        assertEquals("FooAlias", aliasCache.get("com.example.Foo"));

        // --------------------------------------------------------------
        // 2. Remove aliases matching a pattern that *does* match the entry
        // --------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");
        assertFalse("Alias for com.example.Foo should have been removed", aliasCache.containsKey("com.example.Foo"));

        // --------------------------------------------------------------
        // 3. Add another alias and attempt removal with a non‑matching pattern
        // --------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Bar", "BarAlias");
        assertTrue("Alias for com.example.Bar should be present", aliasCache.containsKey("com.example.Bar"));

        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("org.other.*");
        // The entry must remain because the pattern does not match
        assertTrue("Alias for com.example.Bar should remain after non‑matching removal",
                aliasCache.containsKey("com.example.Bar"));
    }
}
