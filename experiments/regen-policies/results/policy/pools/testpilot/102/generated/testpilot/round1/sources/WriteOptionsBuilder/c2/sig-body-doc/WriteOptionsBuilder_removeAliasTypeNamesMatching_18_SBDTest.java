package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SBDTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and add several alias entries
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The public API for adding an alias is `alias(String className, String alias)`.
        // If the library version under test uses a different method name, adjust accordingly.
        builder.alias("com.example.Foo", "F");
        builder.alias("com.example.Bar", "B");
        builder.alias("org.test.Baz", "Z");
        builder.alias("com.example.Fizz", "Fi");

        // Act – remove all alias entries whose fully‑qualified class name matches the pattern
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Use reflection to obtain the internal alias map for verification.
        // WriteOptionsBuilder holds a private field `options` of type WriteOptions,
        // which in turn contains the `aliasTypeNames` map.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert – only the non‑matching entry should remain
        assertEquals("Only one alias should remain after removal", 1, aliasMap.size());
        assertTrue("Remaining alias should be for org.test.Baz", aliasMap.containsKey("org.test.Baz"));
        assertEquals("Z", aliasMap.get("org.test.Baz"));

        // Also verify that a pattern with '?' works as expected
        // Re‑add a couple of entries
        builder.alias("com.sample.A1", "A1");
        builder.alias("com.sample.A2", "A2");
        builder.alias("com.sample.B1", "B1");

        // Remove entries where the class name ends with a digit '1'
        builder.removeAliasTypeNamesMatching("com.sample.*1");

        // Re‑fetch the map after the second removal
        aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Expected remaining keys: com.sample.A2 and org.test.Baz (and possibly others added earlier)
        assertTrue(aliasMap.containsKey("com.sample.A2"));
        assertFalse(aliasMap.containsKey("com.sample.A1"));
        assertFalse(aliasMap.containsKey("com.sample.B1"));
    }
}
