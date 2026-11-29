package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAliasTypeNamesMatching_18_SBTest {

    @Test
    public void testRemoveAliasTypeNamesMatching() throws Exception {
        // Arrange – create a builder and register a few alias type names
        WriteOptionsBuilder builder = new WriteOptionsBuilder();   // <-- fixed instantiation
        builder.aliasTypeName("com.example.Foo", "FooAlias");
        builder.aliasTypeName("com.example.Bar", "BarAlias");
        builder.aliasTypeName("org.test.FooBar", "FB");

        // Act – remove all alias entries whose type name matches the wildcard pattern
        builder.removeAliasTypeNamesMatching("com.example.*");

        // Build the options and obtain the internal alias map via reflection
        WriteOptions options = builder.build();
        Map<String, String> aliasMap = getAliasMap(options);

        // Assert – only the non‑matching entry should remain
        assertEquals("Exactly one alias entry should remain after removal", 1, aliasMap.size());
        assertTrue("The remaining key should be the non‑matching one",
                aliasMap.containsKey("org.test.FooBar"));
        assertEquals("FB", aliasMap.get("org.test.FooBar"));

        // Act – invoke the method with a pattern that matches nothing
        builder.removeAliasTypeNamesMatching("non.existing.*");
        WriteOptions optionsAfterNoMatch = builder.build();
        Map<String, String> aliasMapAfterNoMatch = getAliasMap(optionsAfterNoMatch);

        // Assert – the map should be unchanged
        assertEquals("Map size should stay the same when pattern matches nothing", 1, aliasMapAfterNoMatch.size());
        assertTrue("The same key should still be present",
                aliasMapAfterNoMatch.containsKey("org.test.FooBar"));
    }

    /**
     * Uses reflection to extract the private {@code aliasTypeNames} map from a {@link WriteOptions}
     * instance. The field name is taken from the source comment in the original class.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(WriteOptions options) throws Exception {
        Field field = WriteOptions.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        return (Map<String, String>) field.get(options);
    }
}
