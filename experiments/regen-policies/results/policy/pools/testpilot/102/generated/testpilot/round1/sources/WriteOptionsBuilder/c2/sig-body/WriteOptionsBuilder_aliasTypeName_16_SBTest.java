package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = String.class;
        String alias = "MyString";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(targetClass, alias);

        // Assert that the fluent API returns the same builder instance
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private 'aliasTypeNames' map
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("alias map should not be null", aliasMap);
        assertTrue("alias map should contain the target class name as key",
                aliasMap.containsKey(targetClass.getName()));
        assertEquals("alias map should associate the class name with the provided alias",
                alias, aliasMap.get(targetClass.getName()));
    }
}
