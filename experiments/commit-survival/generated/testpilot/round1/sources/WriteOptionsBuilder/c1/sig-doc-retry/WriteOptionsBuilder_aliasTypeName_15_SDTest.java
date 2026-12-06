package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addTypeAlias(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_15_SDTest {

    @Test
    public void testAliasTypeName() {
        // a simple class to be aliased
        class Dummy {}

        // Build WriteOptions with an alias for Dummy
        WriteOptions options = new WriteOptionsBuilder()
                .addTypeAlias(Dummy.class, "D")
                .build();

        // Verify that the options object is not null
        assertNotNull("WriteOptions should not be null", options);

        // Retrieve the alias map from the options
        Map<String, String> aliasMap = options.getTypeAliases();

        // Verify the map exists and contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for Dummy class should be stored",
                "D", aliasMap.get(Dummy.class.getName()));
    }
}
