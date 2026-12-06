package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Use reflection to inspect the private alias map inside the builder
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the alias was correctly stored
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertEquals("Alias map should contain the correct mapping",
                "FooAlias", aliasMap.get("com.example.Foo"));
    }
}
