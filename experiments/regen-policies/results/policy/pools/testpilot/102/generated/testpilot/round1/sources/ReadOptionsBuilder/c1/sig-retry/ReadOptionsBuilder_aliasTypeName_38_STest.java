package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_STest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register an alias and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "listAlias");

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Build the ReadOptions
        ReadOptions options = builder.build();

        // The alias map is stored inside ReadOptions; access it via reflection
        Field aliasField = options.getClass().getDeclaredField("typeNameAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

        // The alias map should be non‑null and contain the expected entry
        assertNotNull("Alias map should not be null after building options", aliasMap);
        assertEquals("Alias for java.util.ArrayList should be stored correctly",
                "listAlias", aliasMap.get("java.util.ArrayList"));

        // A type that was not aliased should not be present in the map
        assertNull("Unregistered type should not have an alias", aliasMap.get("java.util.HashMap"));
    }
}
