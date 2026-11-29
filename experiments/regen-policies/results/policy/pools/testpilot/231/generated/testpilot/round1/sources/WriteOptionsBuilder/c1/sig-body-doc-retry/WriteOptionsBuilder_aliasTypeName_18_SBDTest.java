package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_18_SBDTest {

    /** Simple class used for aliasing in the test. */
    private static class Dummy {}

    @Test
    public void testAliasTypeName() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an alias for the Dummy class
        builder.aliasTypeName(Dummy.class, "D");

        // Build the options object to inspect the internal state
        WriteOptions options = builder.build();

        // Assert – the alias map contains the expected entry
        // The public accessor in the current version of WriteOptions is getAliasMap()
        Map<String, String> aliasMap = options.getAliasMap();
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for Dummy class should be stored",
                "D", aliasMap.get(Dummy.class.getName()));
    }
}
