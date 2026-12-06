package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for a fully‑qualified class name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String originalType = "java.util.ArrayList";
        String alias = "AL";

        // Act: register the alias and build the WriteOptions instance
        builder.aliasTypeName(originalType, alias);
        WriteOptions options = builder.build();

        // Assert: the alias map inside WriteOptions contains the expected entry
        Map<String, String> aliasMap = options.getTypeAliases();
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the original type name", aliasMap.containsKey(originalType));
        assertEquals("Alias value should match the one supplied", alias, aliasMap.get(originalType));
    }
}
