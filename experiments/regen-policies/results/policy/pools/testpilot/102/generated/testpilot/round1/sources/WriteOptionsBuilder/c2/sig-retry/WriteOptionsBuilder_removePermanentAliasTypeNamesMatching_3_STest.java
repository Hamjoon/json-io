package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static map that holds the permanent alias type names
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // Add a permanent alias that we will later try to remove
        String className = "com.cedarsoftware.io.TestClass";
        String alias = "TC";
        // The correct public API method is addPermanentAlias, not addPermanentAliasTypeName
        WriteOptionsBuilder.addPermanentAlias(className, alias);

        // Verify that the alias was added
        assertTrue("Alias map should contain the added class name", aliasMap.containsKey(className));
        assertEquals("Alias value should match the one added", alias, aliasMap.get(className));

        // Remove aliases matching a pattern that includes the class we added
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.*");

        // Verify that the alias has been removed
        assertFalse("Alias map should no longer contain the class name after removal",
                aliasMap.containsKey(className));
    }
}
