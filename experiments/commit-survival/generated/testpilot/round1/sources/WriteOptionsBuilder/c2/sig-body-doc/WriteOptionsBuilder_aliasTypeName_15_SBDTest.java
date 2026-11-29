package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_15_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> type = java.util.ArrayList.class;
        String alias = "ListAlias";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(type, alias);

        // Verify that the builder is returned for chaining
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to access the private 'aliasTypeNames' map inside the options object
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert that the alias was correctly stored
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the type name as a key", aliasMap.containsKey(type.getName()));
        assertEquals("Alias value should match the provided alias", alias, aliasMap.get(type.getName()));
    }
}
