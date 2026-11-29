package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Build the ReadOptions and verify the alias map contains the expected entry
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertTrue("Alias map should contain the registered alias",
                options.getAliasMap().containsKey("MyDate"));
        assertEquals("Alias should map to the correct class",
                java.util.Date.class, options.getAliasMap().get("MyDate"));
    }
}
