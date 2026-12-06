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
        // Ensure a clean state before the test
        clearPermanentAliases();

        // Add two permanent alias entries using the public API that actually exists
        MetaUtils.addPermanentAlias("com.example.Foo", "F");
        MetaUtils.addPermanentAlias("com.example.Bar", "B");

        // Verify both entries are present
        Map<String, String> before = MetaUtils.getPermanentAliasMap();
        assertEquals("Setup failed – expected 2 aliases", 2, before.size());
        assertTrue(before.containsKey("com.example.Foo"));
        assertTrue(before.containsKey("com.example.Bar"));

        // Remove aliases whose class name matches the pattern
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.F*");

        // Verify that only the matching entry was removed
        Map<String, String> after = MetaUtils.getPermanentAliasMap();
        assertEquals("Only one alias should remain", 1, after.size());
        assertFalse("Foo alias should have been removed", after.containsKey("com.example.Foo"));
        assertTrue("Bar alias should remain", after.containsKey("com.example.Bar"));
        assertEquals("B", after.get("com.example.Bar"));
    }

    /**
     * Clears the internal permanent‑alias map in {@link MetaUtils}.
     * The map is private, so reflection is used.
     */
    private void clearPermanentAliases() throws Exception {
        Field field = MetaUtils.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) field.get(null);
        map.clear();
    }
}
