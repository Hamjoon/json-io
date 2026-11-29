package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_17_SBDTest {

    // Simple classes used for alias registration
    public static class Foo {}
    public static class Bar {}

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Build a WriteOptionsBuilder and register two aliases
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .aliasTypeName("F", Foo.class)
                .aliasTypeName("B", Bar.class);

        // Verify that both entries are present before removal
        Map<String, String> aliasMap = getAliasMap(builder);
        assertEquals("Both aliases should be present initially", 2, aliasMap.size());
        assertTrue(aliasMap.containsKey(Foo.class.getName()));
        assertTrue(aliasMap.containsKey(Bar.class.getName()));

        // Remove aliases whose type name matches the pattern "*Foo*"
        builder.removeAliasTypeNamesMatching("*Foo*");

        // After removal, only the Bar entry should remain
        aliasMap = getAliasMap(builder);
        assertEquals("Only one alias should remain after removal", 1, aliasMap.size());
        assertFalse("Foo entry should have been removed", aliasMap.containsKey(Foo.class.getName()));
        assertTrue("Bar entry should still be present", aliasMap.containsKey(Bar.class.getName()));
        assertEquals("Alias for Bar should be unchanged", "B", aliasMap.get(Bar.class.getName()));

        // Attempt to remove with a pattern that matches nothing; map should stay unchanged
        builder.removeAliasTypeNamesMatching("non.existing.*");
        aliasMap = getAliasMap(builder);
        assertEquals("Map size should stay the same when pattern matches nothing", 1, aliasMap.size());
        assertTrue(aliasMap.containsKey(Bar.class.getName()));
    }

    /**
     * Uses reflection to obtain the internal aliasTypeNames map from a WriteOptionsBuilder instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'aliasTypeNames' field inside the options object
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        return (Map<String, String>) aliasMapField.get(options);
    }
}
