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

        // Assert: the built ReadOptions must contain the alias mapping
        Map<String, Class<?>> aliasMap = options.getPermanentAliases();
        assertNotNull("Permanent alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the defined alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class",
                SampleClass.class, aliasMap.get(alias));
    }
}
