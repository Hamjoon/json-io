package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typeName = "com.example.MyClass";
        String alias = "MyAlias";

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert that the builder returns itself for chaining
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal alias map (named 'typeAliases' in the source)
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the alias was correctly stored
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey(typeName));
        assertEquals("Alias value should match the one supplied", alias, aliasMap.get(typeName));
    }
}
