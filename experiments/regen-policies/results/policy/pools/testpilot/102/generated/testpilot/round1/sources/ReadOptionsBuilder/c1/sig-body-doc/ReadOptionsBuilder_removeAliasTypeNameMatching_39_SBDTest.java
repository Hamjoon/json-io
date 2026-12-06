package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removeAliasTypeNameMatching_39_SBDTest {

    @Test
    public void testRemoveAliasTypeNameMatching() throws Exception {
        // Arrange – create a builder and register a few alias → type mappings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("listAlias", java.util.ArrayList.class);
        builder.aliasTypeName("mapAlias", java.util.HashMap.class);
        builder.aliasTypeName("stringAlias", java.lang.String.class);

        // Use reflection to obtain the internal alias map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Verify that all three entries are present before removal
        assertEquals("Pre‑condition: three alias entries expected", 3, aliasMap.size());
        assertTrue(aliasMap.containsValue("java.util.ArrayList"));
        assertTrue(aliasMap.containsValue("java.util.HashMap"));
        assertTrue(aliasMap.containsValue("java.lang.String"));

        // Act – remove aliases whose fully‑qualified class name matches the wildcard "*List"
        builder.removeAliasTypeNameMatching("*List");

        // Assert – the ArrayList entry should be gone, others remain
        assertEquals("After removal only two alias entries should remain", 2, aliasMap.size());
        assertFalse("ArrayList entry should have been removed", aliasMap.containsValue("java.util.ArrayList"));
        assertTrue("HashMap entry should remain", aliasMap.containsValue("java.util.HashMap"));
        assertTrue("String entry should remain", aliasMap.containsValue("java.lang.String"));
    }
}
