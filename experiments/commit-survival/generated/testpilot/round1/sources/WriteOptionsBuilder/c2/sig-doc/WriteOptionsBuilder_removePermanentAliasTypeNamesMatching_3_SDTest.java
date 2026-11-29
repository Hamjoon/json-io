package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static cache that holds permanent alias mappings.
        Field cacheField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> cache = (Map<String, String>) cacheField.get(null);

        // Ensure a clean state for the test.
        cache.clear();

        // Populate the cache with a few entries.
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Bar", "BarAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("org.sample.Baz", "BazAlias");

        // Verify that all entries are present before removal.
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("com.example.Foo"));
        assertTrue(cache.containsKey("com.example.Bar"));
        assertTrue(cache.containsKey("org.sample.Baz"));

        // Remove aliases whose class name matches the pattern "com.example.F*"
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.F*");

        // The entry for com.example.Foo should be removed; others must stay.
        assertEquals(2, cache.size());
        assertFalse("Foo alias should have been removed", cache.containsKey("com.example.Foo"));
        assertTrue("Bar alias should remain", cache.containsKey("com.example.Bar"));
        assertTrue("Baz alias should remain", cache.containsKey("org.sample.Baz"));

        // Now test a pattern that matches the remaining entries.
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*Bar");
        assertEquals(1, cache.size());
        assertFalse(cache.containsKey("com.example.Bar"));
        assertTrue(cache.containsKey("org.sample.Baz"));

        // Finally, clean up the cache to avoid side‑effects for other tests.
        cache.clear();
    }
}
