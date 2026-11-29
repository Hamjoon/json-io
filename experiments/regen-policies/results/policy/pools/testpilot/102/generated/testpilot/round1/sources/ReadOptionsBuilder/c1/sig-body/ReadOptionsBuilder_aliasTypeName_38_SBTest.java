package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias using the method under test
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to access the private alias map inside the builder
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the type name as a key", aliasMap.containsKey("com.example.Foo"));
        assertEquals("Alias map should map the type name to the provided alias",
                "FooAlias", aliasMap.get("com.example.Foo"));
    }
}
