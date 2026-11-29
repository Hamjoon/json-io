package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_18_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an alias for java.lang.String
        WriteOptionsBuilder returned = builder.aliasTypeName(String.class, "Str");

        // Verify that the builder returns itself for chaining
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the map that stores the aliases is called 'aliasTypeNames'
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the key for String.class", aliasMap.containsKey(String.class.getName()));
        assertEquals("Alias value should be the one supplied", "Str", aliasMap.get(String.class.getName()));
    }
}
