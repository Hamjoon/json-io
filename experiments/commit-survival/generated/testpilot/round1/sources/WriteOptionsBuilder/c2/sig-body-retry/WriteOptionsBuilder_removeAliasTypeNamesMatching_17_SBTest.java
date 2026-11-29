package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register several alias type names using real classes
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("java.lang.String", "StrAlias")
                .aliasTypeName("java.lang.Integer", "IntAlias")
                .aliasTypeName("java.util.ArrayList", "ListAlias");

        // Act – remove all alias entries whose original type name matches the pattern "java.lang.*"
        builder.removeAliasTypeNamesMatching("java.lang.*");

        // Use reflection to obtain the internal alias map from the builder's options
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert – only the non‑matching entry remains
        assertEquals("Exactly one alias entry should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining entry should be the one that does not match the pattern",
                aliasMap.containsKey("java.util.ArrayList"));
        assertEquals("Alias value should be preserved", "ListAlias", aliasMap.get("java.util.ArrayList"));
    }
}
