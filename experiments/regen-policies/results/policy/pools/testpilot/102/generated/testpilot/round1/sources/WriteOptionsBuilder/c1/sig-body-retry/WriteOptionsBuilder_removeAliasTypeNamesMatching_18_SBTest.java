package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and manually populate its alias map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Directly insert alias entries via reflection (avoids reliance on a missing addAlias method)
        Map<String, String> aliasMap = getAliasMap(builder);
        aliasMap.put("Alpha", Dummy1.class.getName());
        aliasMap.put("Beta", Dummy2.class.getName());
        aliasMap.put("AlphaBeta", Dummy3.class.getName());

        // Act – remove all alias names that start with "Alpha"
        builder.removeAliasTypeNamesMatching("Alpha*");

        // Assert – verify that only the matching keys were removed
        Map<String, String> afterRemoval = getAliasMap(builder);
        assertFalse("Alias 'Alpha' should have been removed", afterRemoval.containsKey("Alpha"));
        assertFalse("Alias 'AlphaBeta' should have been removed", afterRemoval.containsKey("AlphaBeta"));
        assertTrue("Alias 'Beta' should remain", afterRemoval.containsKey("Beta"));
    }

    /**
     * Uses reflection to obtain the internal alias map from a WriteOptionsBuilder instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder has a private field named 'options'
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (WriteOptions) has a private field named 'aliasTypeNames'
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        return (Map<String, String>) aliasMapField.get(options);
    }

    // Dummy classes used only for alias registration
    private static class Dummy1 {}
    private static class Dummy2 {}
    private static class Dummy3 {}
}
