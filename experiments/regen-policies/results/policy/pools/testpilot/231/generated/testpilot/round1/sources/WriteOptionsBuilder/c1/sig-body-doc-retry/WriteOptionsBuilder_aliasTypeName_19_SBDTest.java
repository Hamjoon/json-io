package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Use a class that is guaranteed to exist on the classpath.
        String typeName = java.util.ArrayList.class.getName(); // "java.util.ArrayList"
        String alias = "ListAlias";

        // Act
        builder.aliasTypeName(typeName, alias);

        // Access the private map that stores the aliases.
        // The field name in WriteOptionsBuilder is "typeAliases".
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Assert
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey(typeName));
        assertEquals("Alias stored in the map should match the supplied alias", alias, aliasMap.get(typeName));
    }
}
