package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SDTest {

    // Simple test classes used for alias registration
    public static class TestClass1 {}
    public static class TestClass2 {}

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Create a builder and register a few aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addAlias("tc1", TestClass1.class);
        builder.addAlias("tc2", TestClass2.class);
        builder.addAlias("str", String.class);   // control entry that should stay

        // Verify that the aliases are present before removal
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);
        assertTrue(aliasMap.containsKey("tc1"));
        assertTrue(aliasMap.containsKey("tc2"));
        assertTrue(aliasMap.containsKey("str"));

        // Remove aliases whose fully‑qualified class name matches the wildcard pattern
        // "*TestClass*" matches both TestClass1 and TestClass2 but not java.lang.String
        builder.removeAliasTypeNamesMatching("*TestClass*");

        // Re‑read the map after removal
        @SuppressWarnings("unchecked")
        Map<String, String> afterRemoval = (Map<String, String>) aliasField.get(builder);

        // The two test class aliases must have been removed
        assertFalse(afterRemoval.containsKey("tc1"));
        assertFalse(afterRemoval.containsKey("tc2"));

        // The unrelated alias must remain untouched
        assertTrue(afterRemoval.containsKey("str"));
    }
}
