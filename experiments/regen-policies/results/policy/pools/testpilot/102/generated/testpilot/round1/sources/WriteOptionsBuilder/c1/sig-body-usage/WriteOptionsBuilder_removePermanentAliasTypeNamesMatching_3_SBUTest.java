package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(null);

        // Keys used for the test
        String matchingKey   = "com.test.MyClass";
        String nonMatchingKey = "org.other.OtherClass";

        // Preserve any existing values for the test keys so we can restore them later
        String originalMatchingValue   = aliasMap.get(matchingKey);
        String originalNonMatchingValue = aliasMap.get(nonMatchingKey);

        try {
            // Insert test entries
            aliasMap.put(matchingKey,   "aliasMatching");
            aliasMap.put(nonMatchingKey, "aliasNonMatching");

            // Verify both entries are present before removal
            assertTrue(aliasMap.containsKey(matchingKey));
            assertTrue(aliasMap.containsKey(nonMatchingKey));

            // Invoke the method under test
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.test.*");

            // The matching entry should be removed; the non‑matching entry must stay
            assertFalse("The matching alias should have been removed", aliasMap.containsKey(matchingKey));
            assertTrue("The non‑matching alias should remain", aliasMap.containsKey(nonMatchingKey));
            assertEquals("aliasNonMatching", aliasMap.get(nonMatchingKey));
        } finally {
            // Restore the original state of the map to avoid side‑effects for other tests
            if (originalMatchingValue != null) {
                aliasMap.put(matchingKey, originalMatchingValue);
            } else {
                aliasMap.remove(matchingKey);
            }

            if (originalNonMatchingValue != null) {
                aliasMap.put(nonMatchingKey, originalNonMatchingValue);
            } else {
                aliasMap.remove(nonMatchingKey);
            }
        }
    }
}
