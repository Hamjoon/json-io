package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBTest {

    /**
     * Tests that {@link ReadOptionsBuilder#addPermanentAlias(Class, String)} correctly stores the alias
     * in the internal {@code BASE_ALIAS_MAPPINGS} map and that a subsequent call for the same class
     * overwrites the previous alias.
     */
    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static map that holds the alias mappings.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test.
        aliasMap.clear();

        // First alias insertion.
        ReadOptionsBuilder.addPermanentAlias(String.class, "myString");
        assertEquals("Alias map should contain exactly one entry after first insertion",
                1, aliasMap.size());
        assertEquals("myString", aliasMap.get(String.class.getName()));

        // Adding a second alias for a different class.
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "myInt");
        assertEquals("Alias map should contain two entries after second insertion",
                2, aliasMap.size());
        assertEquals("myInt", aliasMap.get(Integer.class.getName()));

        // Overwrite the alias for the first class.
        ReadOptionsBuilder.addPermanentAlias(String.class, "newString");
        assertEquals("Alias map should still contain two entries after overwriting an existing key",
                2, aliasMap.size());
        assertEquals("newString", aliasMap.get(String.class.getName()));
    }
}
