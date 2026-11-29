package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // ------------------------------------------------------------
        // Locate the static alias map inside ReadOptionsBuilder.
        // The exact field name is not part of the public API, so we
        // search for a static Map whose name contains "alias".
        // ------------------------------------------------------------
        Field aliasMapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && Modifier.isStatic(f.getModifiers())
                    && f.getName().toLowerCase().contains("alias")) {
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the permanent alias map field in ReadOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(null);

        // ------------------------------------------------------------
        // Ensure a clean state for the keys we are going to use.
        // ------------------------------------------------------------
        aliasMap.remove("com.example.Foo");
        aliasMap.remove("com.example.Bar");
        aliasMap.remove("org.other.Baz");

        // ------------------------------------------------------------
        // Populate the map with test data:
        //   - Two entries that match the pattern "com.example.*"
        //   - One entry that does NOT match the pattern.
        // ------------------------------------------------------------
        aliasMap.put("com.example.Foo", "F");
        aliasMap.put("com.example.Bar", "B");
        aliasMap.put("org.other.Baz", "Z");

        // ------------------------------------------------------------
        // Invoke the method under test.
        // The implementation expects a regular‑expression pattern,
        // not a simple wildcard.  Therefore we supply a proper regex.
        // ------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

        // ------------------------------------------------------------
        // Verify that matching entries have been removed while the
        // non‑matching entry remains untouched.
        // ------------------------------------------------------------
        assertFalse("Alias for com.example.Foo should have been removed",
                aliasMap.containsKey("com.example.Foo"));
        assertFalse("Alias for com.example.Bar should have been removed",
                aliasMap.containsKey("com.example.Bar"));
        assertTrue("Alias for org.other.Baz should remain",
                aliasMap.containsKey("org.other.Baz"));
    }
}
