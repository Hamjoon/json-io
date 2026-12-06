package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Find the internal permanent‑alias cache via reflection.
        // The field name may change between library versions, so we locate the first
        // static field of type Map<String,String>.
        Field cacheField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent‑alias cache field in WriteOptionsBuilder", cacheField);
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasCache = (Map<String, String>) cacheField.get(null);

        // Ensure a clean start.
        aliasCache.clear();

        // Populate the cache with two entries.
        WriteOptionsBuilder.addPermanentAlias(Date.class, "MyDate");
        WriteOptionsBuilder.addPermanentAlias(String.class, "MyString");

        // Verify both entries are present.
        assertTrue("Alias for java.util.Date should be present", aliasCache.containsKey(Date.class.getName()));
        assertTrue("Alias for java.lang.String should be present", aliasCache.containsKey(String.class.getName()));

        // Remove aliases whose class names match the pattern "java.util.*".
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.util.*");

        // The java.util.Date entry must have been removed.
        assertFalse("Alias for java.util.Date should have been removed", aliasCache.containsKey(Date.class.getName()));
        // The java.lang.String entry must remain untouched.
        assertTrue("Alias for java.lang.String should remain", aliasCache.containsKey(String.class.getName()));
    }
}
