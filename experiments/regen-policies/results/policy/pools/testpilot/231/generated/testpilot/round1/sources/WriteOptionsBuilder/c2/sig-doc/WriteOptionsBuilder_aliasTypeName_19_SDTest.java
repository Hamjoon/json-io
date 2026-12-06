package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: add an alias and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.aliasTypeName("java.util.Date", "DateAlias");

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the WriteOptions to inspect the internal alias map
        WriteOptions options = builder.build();

        // The alias map should contain exactly one entry with the expected key/value
        Map<String, String> aliasMap = options.getTypeAliases();
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias value should match the one supplied", "DateAlias", aliasMap.get("java.util.Date"));
    }
}
