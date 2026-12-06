package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SBUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal map that holds permanent alias mappings
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(null);

        // Keys used for the test
        String matchingKey = "com.example.TestClass";
        String nonMatchingKey = "org.other.OtherClass";

        // Preserve any pre‑existing values for these keys (unlikely but safe)
        String originalMatching = aliasMap.get(matchingKey);
        String originalNonMatching = aliasMap.get(nonMatchingKey);

        // Ensure a clean start for the test
        aliasMap.remove(matchingKey);
        aliasMap.remove(nonMatchingKey);

        try {
            // Populate the map with one entry that should be removed and one that should stay
            aliasMap.put(matchingKey, "TC");
            aliasMap.put(nonMatchingKey, "OC");

            // Invoke the method under test with a pattern that matches only the first key
            WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Verify that the matching entry was removed
            assertFalse("The alias for com.example.TestClass should have been removed",
                    aliasMap.containsKey(matchingKey));

            // Verify that the non‑matching entry is still present
            assertTrue("The alias for org.other.OtherClass should remain",
                    aliasMap.containsKey(nonMatchingKey));
        } finally {
            // Restore the original state to avoid side effects for other tests
            if (originalMatching != null) {
                aliasMap.put(matchingKey, originalMatching);
            } else {
                aliasMap.remove(matchingKey);
            }
            if (originalNonMatching != null) {
                aliasMap.put(nonMatchingKey, originalNonMatching);
            } else {
                aliasMap.remove(nonMatchingKey);
            }
        }
    }
}
