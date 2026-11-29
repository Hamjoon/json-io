package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDUTest {

    /**
     * This test verifies that {@code WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(String)}
     * correctly removes entries from the internal permanent‑alias cache whose class names match the
     * supplied wildcard pattern.
     *
     * <p>The test performs the following steps:
     * <ol>
     *   <li>Obtains the private static {@code Map<?,String>} that stores permanent aliases
     *       via reflection and clears it to guarantee a clean start.</li>
     *   <li>Adds a permanent alias for {@code java.lang.String} using the public API.</li>
     *   <li>Confirms that the alias map now contains the entry for {@code java.lang.String}.</li>
     *   <li>Invokes {@code removePermanentAliasTypeNamesMatching} with a pattern that matches the
     *       class name and verifies that the entry has been removed.</li>
     *   <li>Repeats the add‑remove cycle with a pattern that does <em>not</em> match to ensure the
     *       entry remains untouched.</li>
     * </ol>
     *
     * <p>The test accesses the internal cache only via reflection; the public API is exercised
     * exactly as a library user would use it.</p>
     */
    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain and clear the internal permanent‑alias map.
        // --------------------------------------------------------------------
        Field aliasField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                // The library stores the permanent alias map as a static Map.
                // We accept the first static Map we encounter.
                aliasField = f;
                break;
            }
        }
        assertNotNull("Could not locate the static alias map field in WriteOptionsBuilder", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, String> aliasMap = (Map<Object, String>) aliasField.get(null);
        aliasMap.clear();

        // --------------------------------------------------------------------
        // 2. Add a permanent alias for java.lang.String.
        // --------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAlias(String.class, "MyString");

        // --------------------------------------------------------------------
        // 3. Verify the alias is present.
        // --------------------------------------------------------------------
        assertTrue("Alias map should contain entry for java.lang.String after addition",
                aliasMap.containsKey(String.class));
        assertEquals("Alias value should be the one we added",
                "MyString", aliasMap.get(String.class));

        // --------------------------------------------------------------------
        // 4. Remove using a matching pattern and verify removal.
        // --------------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.lang.*");
        assertFalse("Alias map should no longer contain java.lang.String after matching removal",
                aliasMap.containsKey(String.class));

        // --------------------------------------------------------------------
        // 5. Add the alias again, then attempt removal with a non‑matching pattern.
        // --------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAlias(String.class, "MyString");
        assertTrue("Alias map should contain entry again after re‑addition",
                aliasMap.containsKey(String.class));

        // Pattern that does NOT match java.lang.String
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");
        assertTrue("Alias map should still contain java.lang.String after non‑matching removal",
                aliasMap.containsKey(String.class));

        // Clean up for any subsequent tests.
        aliasMap.clear();
    }
}
