package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SBDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the internal BASE_ALIAS_MAPPINGS map via reflection.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test.
        aliasMap.clear();

        // Populate the map with a few entries.
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("com.example.Bar", "BarAlias");
        aliasMap.put("org.test.Baz", "BazAlias");

        // Invoke the method under test with a regex pattern that matches the intended keys.
        // The implementation of removePermanentAliasTypeNamesMatching expects a regular expression,
        // so we escape the dots and use ".*" to match any characters after the package prefix.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.example\\..*");

        // Verify that only the non‑matching entry remains.
        assertThat(aliasMap.keySet(), Matchers.containsInAnyOrder("org.test.Baz"));
        assertFalse("Entry for com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
        assertFalse("Entry for com.example.Bar should have been removed", aliasMap.containsKey("com.example.Bar"));
    }
}
