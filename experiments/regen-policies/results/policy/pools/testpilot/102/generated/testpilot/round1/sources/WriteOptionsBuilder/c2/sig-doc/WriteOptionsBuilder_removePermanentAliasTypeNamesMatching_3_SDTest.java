package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // --------------------------------------------------------------------
        // Locate the private static alias map inside WriteOptionsBuilder.
        // The exact field name is not part of the public API, so we locate it
        // by type (Map) and by a name that contains "alias".
        // --------------------------------------------------------------------
        Field aliasField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && Modifier.isStatic(f.getModifiers())) {
                if (f.getName().toLowerCase().contains("alias")) {
                    aliasField = f;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate the permanent alias map field in WriteOptionsBuilder", aliasField);
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(null);
        assertNotNull("Alias map should not be null", aliasMap);

        // --------------------------------------------------------------------
        // Prepare a test entry in the alias map.
        // --------------------------------------------------------------------
        final String testClassName = "com.cedarsoftware.io.TestAliasClass";
        final String testAlias = "TA";

        // Preserve any existing value for the same key so we can restore it later.
        final String previousValue = aliasMap.get(testClassName);
        try {
            aliasMap.put(testClassName, testAlias);
            assertTrue("Alias map should contain the test entry before removal",
                    aliasMap.containsKey(testClassName));

            // ----------------------------------------------------------------
            // Invoke the method under test with a pattern that matches the class name.
            // ----------------------------------------------------------------
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.TestAlias*");

            // ----------------------------------------------------------------
            // Verify that the entry has been removed.
            // ----------------------------------------------------------------
            assertFalse("Alias map should no longer contain the test entry after removal",
                    aliasMap.containsKey(testClassName));
        } finally {
            // ----------------------------------------------------------------
            // Restore the original state of the alias map to avoid side‑effects for
            // other tests that might run in the same JVM.
            // ----------------------------------------------------------------
            if (previousValue != null) {
                aliasMap.put(testClassName, previousValue);
            } else {
                aliasMap.remove(testClassName);
            }
        }
    }
}
