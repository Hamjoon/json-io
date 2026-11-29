package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentAlias(Class, String)}.
 */
public class ReadOptionsBuilder_addPermanentAlias_4_STest {

    // Simple class used for aliasing in the test
    public static class SampleClass {
        // no content needed
    }

    @Test
    public void testAddPermanentAlias() {
        // Arrange: create a builder and define an alias
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "sample-alias";

        // Act: add the permanent alias and build the options
        builder.addPermanentAlias(SampleClass.class, alias);
        ReadOptions options = builder.build();

        // Assert: the builder (and consequently the built ReadOptions) must contain the alias mapping.
        // The ReadOptions class in the current version does not expose a public getter for the
        // permanent‑alias map, but the builder does.  The map returned by the builder is the same
        // instance that the ReadOptions holds, so checking the builder is sufficient.
        Map<String, Class<?>> aliasMap = builder.getPermanentAliases();
        assertNotNull("Permanent alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the defined alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class",
                SampleClass.class, aliasMap.get(alias));
    }
}
