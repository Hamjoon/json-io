package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add an alias for java.lang.String
        builder.aliasTypeName(String.class, "Str");

        // Obtain the map that stores the aliases from the built ReadOptions instance.
        Map<String, String> aliasMap = extractAliasMap(builder);

        // Assert – the map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for java.lang.String should be 'Str'",
                "Str", aliasMap.get(String.class.getName()));
        assertTrue("Alias map should contain the key for java.lang.String",
                aliasMap.containsKey(String.class.getName()));

        // Additional check – chaining works and a second alias is stored correctly
        builder.aliasTypeName(Integer.class, "Int")
               .aliasTypeName(Double.class, "Dbl");

        // Re‑extract the map (the same map instance is used, but we read again for clarity)
        Map<String, String> refreshedMap = extractAliasMap(builder);

        assertEquals("Int", refreshedMap.get(Integer.class.getName()));
        assertEquals("Dbl", refreshedMap.get(Double.class.getName()));
    }

    /**
     * Helper that extracts the internal type‑alias map from a {@link ReadOptionsBuilder}.
     * The map lives inside the {@link ReadOptions} object that the builder creates.
     * This method first tries to use the public {@code getTypeAliases()} accessor;
     * if that accessor does not exist (different library version) it falls back to
     * reflection on the private {@code typeAliases} field.
     */
    private static Map<String, String> extractAliasMap(ReadOptionsBuilder builder) throws Exception {
        // Build (or retrieve) the ReadOptions instance from the builder.
        // The builder either has a public build() method or a getReadOptions() method.
        Object readOptions;
        try {
            // Prefer a build() method if present.
            java.lang.reflect.Method buildMethod = builder.getClass().getMethod("build");
            readOptions = buildMethod.invoke(builder);
        } catch (NoSuchMethodException e) {
            // Fall back to a getReadOptions() method.
            java.lang.reflect.Method getMethod = builder.getClass().getMethod("getReadOptions");
            readOptions = getMethod.invoke(builder);
        }

        // Try the public accessor first.
        try {
            java.lang.reflect.Method accessor = readOptions.getClass().getMethod("getTypeAliases");
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) accessor.invoke(readOptions);
            return map;
        } catch (NoSuchMethodException ignored) {
            // No public accessor – use reflection on the private field.
            Field field = readOptions.getClass().getDeclaredField("typeAliases");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) field.get(readOptions);
            return map;
        }
    }
}
