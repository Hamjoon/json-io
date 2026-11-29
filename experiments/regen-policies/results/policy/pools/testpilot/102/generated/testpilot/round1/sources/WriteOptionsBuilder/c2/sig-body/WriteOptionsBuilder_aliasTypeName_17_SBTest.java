package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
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

        // Use the reflection utilities from the library to obtain the private alias map
        AccessorFactory accessorFactory = new AccessorFactory(
                new GetMethodAccessorFactory(),
                new IsMethodAccessorFactory()
        );

        // The internal field that stores the aliases is named "typeAliases" in the library source.
        Accessor accessor = accessorFactory.getAccessor(WriteOptionsBuilder.class, "typeAliases");
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) accessor.get(builder);

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should have been created", aliasMap);
        assertEquals("Alias for com.example.Foo should be FooAlias", "FooAlias", aliasMap.get("com.example.Foo"));
        assertTrue("Alias map should contain exactly one entry", aliasMap.size() == 1);
    }
}
