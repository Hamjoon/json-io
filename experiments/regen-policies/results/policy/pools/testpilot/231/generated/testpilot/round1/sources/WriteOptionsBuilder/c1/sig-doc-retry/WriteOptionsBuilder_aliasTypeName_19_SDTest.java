package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_SDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a class that is guaranteed to exist on the class‑path.
        // The original test used "com.example.FooBar" which does not exist and caused
        // WriteOptionsBuilder.aliasTypeName(...) to throw IllegalArgumentException.
        String existingClassName = java.util.ArrayList.class.getName(); // "java.util.ArrayList"
        String alias = "AL";

        // Act – add an alias and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.aliasTypeName(existingClassName, alias);

        // Assert – the method should return the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Use reflection to inspect the internal alias map (named 'typeAliases' in the builder)
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the map contains the expected entry
        assertNotNull("Alias map should have been created", aliasMap);
        assertEquals("Alias for the given type name should be stored correctly",
                alias, aliasMap.get(existingClassName));

        // Also verify that no other unexpected entries are present
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
    }
}
