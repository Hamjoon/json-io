package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an alias and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the returned builder is the same instance (fluent)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use the library's reflection utilities to obtain the private alias map.
        // AccessorFactory provides a static getAccessor method; we do not instantiate it.
        Accessor accessor = AccessorFactory.getAccessor(WriteOptionsBuilder.class, "typeAliases");

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) accessor.get(builder);

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should have been created", aliasMap);
        assertEquals("Alias for com.example.Foo should be FooAlias", "FooAlias", aliasMap.get("com.example.Foo"));
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
    }
}
