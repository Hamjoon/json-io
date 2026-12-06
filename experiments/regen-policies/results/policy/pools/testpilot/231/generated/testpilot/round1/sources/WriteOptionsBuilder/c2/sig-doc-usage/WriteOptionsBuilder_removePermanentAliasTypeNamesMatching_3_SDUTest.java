package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal permanent‑alias cache via reflection.
        Field cacheField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIASES");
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
