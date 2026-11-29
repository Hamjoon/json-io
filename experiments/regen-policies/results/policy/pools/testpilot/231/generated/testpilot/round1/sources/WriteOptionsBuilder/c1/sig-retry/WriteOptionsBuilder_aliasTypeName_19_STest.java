package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for a fully‑qualified type name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String originalType = "com.example.Foo";
        String alias = "FooAlias";

        // Act: add the alias and build the WriteOptions instance
        builder.aliasTypeName(originalType, alias);
        WriteOptions options = builder.build();

        // Assert: the builder must contain the alias mapping (the public API of WriteOptions
        // does not expose the alias map directly, but the builder does)
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Type alias map should be initialized", builder.getTypeAliases());
        assertTrue("Alias map should contain the original type name",
                builder.getTypeAliases().containsKey(originalType));
        assertEquals("Alias value should match the one supplied",
                alias, builder.getTypeAliases().get(originalType));
    }
}
