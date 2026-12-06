package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Add two permanent aliases
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Bar", "BarAlias");

        // Verify that both entries are present
        assertTrue("Foo alias should be present before removal", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Bar alias should be present before removal", aliasMap.containsKey("com.example.Bar"));

        // Remove aliases whose class name matches the pattern for Foo only
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\.Foo");

        // Foo should be removed, Bar should remain
        assertFalse("Foo alias should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Bar alias should remain after removal of Foo", aliasMap.containsKey("com.example.Bar"));

        // Now remove everything under com.example using a broader pattern
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

        // All entries should now be gone
        assertTrue("All aliases should be removed after broad pattern", aliasMap.isEmpty());
    }
}
