package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – add two permanent alias type names to the static map.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Foo", "FooAlias");
        WriteOptionsBuilder.addPermanentAliasTypeName("com.example.Bar", "BarAlias");

        // Obtain the private static map that holds the permanent aliases.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Verify that both entries are present before removal.
        assertTrue("Foo entry should be present before removal", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Bar entry should be present before removal", aliasMap.containsKey("com.example.Bar"));

        // -----------------------------------------------------------------
        // Act – remove entries whose class name matches the given regex.
        // -----------------------------------------------------------------
        // The pattern matches any class name that starts with "com.example.F"
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\.F.*");

        // -----------------------------------------------------------------
        // Assert – the Foo entry should be gone, Bar should remain.
        // -----------------------------------------------------------------
        assertFalse("Foo entry should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Bar entry should remain untouched", aliasMap.containsKey("com.example.Bar"));

        // -----------------------------------------------------------------
        // Cleanup – restore static state for other tests.
        // -----------------------------------------------------------------
        aliasMap.remove("com.example.Bar");
    }
}
