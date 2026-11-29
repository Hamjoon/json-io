package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_aliasTypeName_17_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Use a class that is guaranteed to exist on the classpath
        String typeName = java.util.ArrayList.class.getName();
        String alias = "ArrayListAlias";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert that the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to access the internal alias map (named 'typeAliases' in the current implementation)
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the alias was correctly stored
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey(typeName));
        assertEquals("Alias value should match the one supplied", alias, aliasMap.get(typeName));
    }
}
