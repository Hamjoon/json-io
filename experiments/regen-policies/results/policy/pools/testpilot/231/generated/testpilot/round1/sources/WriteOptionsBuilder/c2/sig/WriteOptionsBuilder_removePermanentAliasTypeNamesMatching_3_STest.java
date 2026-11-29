package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static Set that holds the permanent alias patterns
        Field setField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES_MATCHING");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> aliasSet = (Set<String>) setField.get(null);

        // Ensure a clean start for the test
        aliasSet.clear();

        // Add a known pattern using the public API
        String pattern = "com.example.*";
        WriteOptionsBuilder.addPermanentAliasTypeNamesMatching(pattern);

        // Verify that the pattern was added
        assertTrue("Pattern should be present after addition", aliasSet.contains(pattern));

        // Now remove the pattern using the method under test
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);

        // Verify that the pattern has been removed
        assertFalse("Pattern should be removed after calling removePermanentAliasTypeNamesMatching", aliasSet.contains(pattern));

        // Clean up: ensure the static set is empty for any subsequent tests
        aliasSet.clear();
    }
}
