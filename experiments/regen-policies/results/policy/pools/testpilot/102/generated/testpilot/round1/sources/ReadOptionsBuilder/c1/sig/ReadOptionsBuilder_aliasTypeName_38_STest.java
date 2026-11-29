package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register an alias and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "listAlias");

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Build the ReadOptions and inspect the alias map
        ReadOptions options = builder.build();

        // The alias map should be non‑null and contain the expected entry
        Map<String, String> aliasMap = options.getTypeNameAliases();
        assertNotNull("Alias map should not be null after building options", aliasMap);
        assertEquals("Alias for java.util.ArrayList should be stored correctly",
                "listAlias", aliasMap.get("java.util.ArrayList"));

        // A type that was not aliased should not be present in the map
        assertNull("Unregistered type should not have an alias", aliasMap.get("java.util.HashMap"));
    }
}
