package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_aliasTypeName_15_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = String.class;
        String alias = "MyString";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(targetClass, alias);

        // Assert fluent return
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

        // Verify that the alias was correctly stored
        assertTrue("Alias map should contain the target class name as a key", aliasMap.containsKey(targetClass.getName()));
        assertEquals("Alias map should associate the target class name with the provided alias",
                alias, aliasMap.get(targetClass.getName()));
    }
}
