package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register an alias for java.util.Date and capture the returned builder
        ReadOptionsBuilder returned = builder.aliasTypeName(java.util.Date.class, "MyDate");

        // Assert: the method returns the same builder instance (for chaining)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions (the object itself does not expose the alias map)
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Verify the alias map via the builder, which holds the registration information
        assertTrue("Alias map should contain the registered alias",
                builder.getAliasMap().containsKey("MyDate"));
        assertEquals("Alias should map to the correct class",
                java.util.Date.class, builder.getAliasMap().get("MyDate"));
    }
}
