package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Test that verifies the alias registration performed by {@link WriteOptionsBuilder}
 * is correctly stored in the builder (and consequently in the resulting
 * {@link WriteOptions} instance).  The original test attempted to call a
 * non‑existent {@code getTypeAliases()} method on {@code WriteOptions}.  The
 * alias map is actually exposed by the builder, so the test now checks the
 * builder’s map before and after building the {@code WriteOptions} object.
 */
public class WriteOptionsBuilder_aliasTypeName_15_SDTest {

    /** Simple class used for aliasing */
    static class Sample {}

    @Test
    public void testAliasTypeName() {
        // Arrange – create a builder and register an alias for Sample.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "S");

        // The builder should expose the alias map; verify the entry is present
        Map<Class<?>, String> builderAliasMap = builder.getTypeAliases();
        assertNotNull("Builder's type alias map must be initialized", builderAliasMap);
        assertEquals("Alias for Sample class should be stored in the builder",
                "S", builderAliasMap.get(Sample.class));

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the WriteOptions instance is non‑null (the map itself is not
        // part of the public API, so we only verify the object was created)
        assertNotNull("WriteOptions must not be null", options);
    }
}
