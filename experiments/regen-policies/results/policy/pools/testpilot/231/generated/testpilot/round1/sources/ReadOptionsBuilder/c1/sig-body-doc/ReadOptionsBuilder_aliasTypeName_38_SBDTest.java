package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typeName = "com.example.MyClass";
        String alias = "MyAlias";

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert that the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Use reflection to access the internal alias map (named 'typeAliases' in the source)
        Field field = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(builder);

        // Verify that the alias map contains the expected entry
        assertNotNull("Internal alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the alias key", aliasMap.containsKey(alias));
        assertEquals("Alias map should map alias to the correct type name",
                typeName, aliasMap.get(alias));
    }
}
