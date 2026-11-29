package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange – create a builder and register an alias for a fully‑qualified type name
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("com.example.Foo", "FooAlias");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the alias map is present and contains the expected entry
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Alias map should be created", options.getTypeNameAliasMap());
        assertEquals("Alias for com.example.Foo should be FooAlias",
                "FooAlias", options.getTypeNameAliasMap().get("com.example.Foo"));

        // Additional check – re‑assigning an alias for the same type overwrites the previous value
        builder.aliasTypeName("com.example.Foo", "NewAlias");
        WriteOptions updatedOptions = builder.build();
        assertEquals("Alias should be overwritten with NewAlias",
                "NewAlias", updatedOptions.getTypeNameAliasMap().get("com.example.Foo"));
    }
}
