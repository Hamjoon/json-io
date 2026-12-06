package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Build a WriteOptionsBuilder with two type aliases
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addAlias("dateAlias", Date.class)
                .addAlias("stringAlias", String.class);

        // Locate the internal map that stores the aliases (the field name is not part of the public API)
        Map<String, String> aliasMap = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> candidate = (Map<String, String>) f.get(builder);
                if (candidate != null && !candidate.isEmpty()) {
                    aliasMap = candidate;
                    break;
                }
            }
        }

        // Sanity checks – the map must have been found and contain both entries
        assertNotNull("Alias map could not be located via reflection", aliasMap);
        assertEquals("Unexpected number of aliases before removal", 2, aliasMap.size());
        assertTrue(aliasMap.containsKey(Date.class.getName()));
        assertTrue(aliasMap.containsKey(String.class.getName()));

        // Remove aliases whose fully‑qualified class name matches the pattern "java.util.*"
        builder.removeAliasTypeNamesMatching("java.util.*");

        // After removal only the String alias should remain
        assertEquals("Alias map should contain only one entry after removal", 1, aliasMap.size());
        assertFalse("Date alias should have been removed", aliasMap.containsKey(Date.class.getName()));
        assertTrue("String alias should remain", aliasMap.containsKey(String.class.getName()));
        assertEquals("Alias value for String should be unchanged", "stringAlias", aliasMap.get(String.class.getName()));
    }
}
