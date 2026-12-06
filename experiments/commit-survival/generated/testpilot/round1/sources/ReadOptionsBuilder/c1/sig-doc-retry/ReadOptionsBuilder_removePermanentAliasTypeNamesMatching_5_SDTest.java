package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDTest {

    @SuppressWarnings("unchecked")
    private static Map<String, String> getPermanentAliasMap() throws Exception {
        // MetaUtils holds the permanent alias map in a private static field.
        // Use reflection to obtain it for test purposes.
        Field field = MetaUtils.class.getDeclaredField("permanentAliasTypeNames");
        field.setAccessible(true);
        return (Map<String, String>) field.get(null);
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – set up a known state in the permanent alias map
        // -----------------------------------------------------------------
        Map<String, String> permanentAliases = getPermanentAliasMap();
        permanentAliases.clear();                     // ensure a clean slate
        permanentAliases.put("com.example.Foo", "F");
        permanentAliases.put("com.example.Bar", "B");
        permanentAliases.put("org.test.FooBar", "FB");

        // -----------------------------------------------------------------
        // Act – remove aliases that match a wildcard pattern
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // -----------------------------------------------------------------
        // Assert – only the matching entries have been removed
        // -----------------------------------------------------------------
        assertFalse("Alias for com.example.Foo should have been removed",
                permanentAliases.containsKey("com.example.Foo"));
        assertFalse("Alias for com.example.Bar should have been removed",
                permanentAliases.containsKey("com.example.Bar"));
        assertTrue("Alias for org.test.FooBar should remain",
                permanentAliases.containsKey("org.test.FooBar"));

        // -----------------------------------------------------------------
        // Act – test the single‑character wildcard '?'
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("org.test.Foo?ar");

        // -----------------------------------------------------------------
        // Assert – the remaining entry matching the pattern is removed
        // -----------------------------------------------------------------
        assertFalse("Alias for org.test.FooBar should have been removed by '?'-pattern",
                permanentAliases.containsKey("org.test.FooBar"));
    }
}
