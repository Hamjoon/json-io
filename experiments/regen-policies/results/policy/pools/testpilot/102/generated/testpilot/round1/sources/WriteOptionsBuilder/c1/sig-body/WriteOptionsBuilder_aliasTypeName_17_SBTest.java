package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an alias and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "F");

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores the aliases.
        // The field name in the actual library is "typeAliases". If the name changes,
        // the test will fail, which is appropriate because the contract of aliasTypeName
        // depends on that internal state.
        Field aliasesField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasesField.get(builder);

        // Verify that the map contains the expected entry.
        assertNotNull("Alias map should have been created", aliasMap);
        assertTrue("Alias map should contain the supplied type name",
                aliasMap.containsKey("com.example.Foo"));
        assertEquals("Alias map should map the type name to the supplied alias",
                "F", aliasMap.get("com.example.Foo"));
    }
}
