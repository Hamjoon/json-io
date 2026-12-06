package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_15_SDTest {

    /** Simple class used for aliasing */
    static class Sample {}

    @Test
    public void testAliasTypeName() {
        // Arrange – create a builder and register an alias for Sample.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "S");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the alias map is present and contains the expected entry
        assertNotNull("WriteOptions must not be null", options);
        assertNotNull("Type alias map must be initialized", options.getTypeAliases());
        assertEquals("Alias for Sample class should be stored",
                "S", options.getTypeAliases().get(Sample.class));
    }
}
