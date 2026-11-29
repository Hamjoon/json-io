package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register a few type aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addAlias("com.example.Foo", "F");
        builder.addAlias("com.example.Bar", "B");
        builder.addAlias("org.test.Baz", "Z");

        // Act – remove all aliases whose fully‑qualified class name matches the pattern
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Assert – use reflection to inspect the internal alias map
        Field mapField;
        try {
            // In json‑io the field is called "typeAliases"
            mapField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            // Fallback to older name "aliases" if the implementation changed
            mapField = WriteOptionsBuilder.class.getDeclaredField("aliases");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        // The two com.example entries must have been removed
        assertFalse("Alias for com.example.Foo should be removed", aliasMap.containsKey("com.example.Foo"));
        assertFalse("Alias for com.example.Bar should be removed", aliasMap.containsKey("com.example.Bar"));

        // The org.test entry must remain untouched
        assertTrue("Alias for org.test.Baz should remain", aliasMap.containsKey("org.test.Baz"));
        assertEquals("Z", aliasMap.get("org.test.Baz"));
    }
}
