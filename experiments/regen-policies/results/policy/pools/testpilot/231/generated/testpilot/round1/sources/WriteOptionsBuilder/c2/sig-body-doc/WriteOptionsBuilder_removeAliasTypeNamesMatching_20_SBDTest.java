package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_20_SBDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Build a WriteOptionsBuilder and register a few alias type names
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .aliasTypeName("com.foo.Bar", "B")
                .aliasTypeName("com.foo.Baz", "Z")
                .aliasTypeName("org.test.Qux", "Q");

        // Verify that the three aliases are present before removal
        Map<String, String> before = getAliasMap(builder);
        assertEquals("Expected three alias entries before removal", 3, before.size());
        assertTrue(before.containsKey("com.foo.Bar"));
        assertTrue(before.containsKey("com.foo.Baz"));
        assertTrue(before.containsKey("org.test.Qux"));

        // Remove aliases whose fully‑qualified class name matches the pattern "com.foo.*"
        builder.removeAliasTypeNamesMatching("com.foo.*");

        // Retrieve the internal alias map after removal
        Map<String, String> after = getAliasMap(builder);

        // Only the non‑matching entry should remain
        assertEquals("Expected only one alias entry after removal", 1, after.size());
        assertFalse("Alias for com.foo.Bar should have been removed", after.containsKey("com.foo.Bar"));
        assertFalse("Alias for com.foo.Baz should have been removed", after.containsKey("com.foo.Baz"));
        assertTrue("Alias for org.test.Qux should remain", after.containsKey("org.test.Qux"));
        assertEquals("Q", after.get("org.test.Qux"));
    }

    /**
     * Uses reflection to obtain the private {@code aliasTypeNames} map from the
     * {@link WriteOptionsBuilder} instance. This avoids depending on any public
     * accessor that may not exist in the library version under test.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getAliasMap(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder holds a WriteOptions instance in a field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class has a field "aliasTypeNames" of type Map<String,String>
        Field aliasField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        return (Map<String, String>) aliasField.get(options);
    }
}
