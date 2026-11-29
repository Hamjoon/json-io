package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_15_SBTest {

    // Simple dummy class used for the alias test
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – call the method under test and capture the returned builder
        WriteOptionsBuilder returned = builder.aliasTypeName(Dummy.class, "MyAlias");

        // Assert – the method should be fluent (return the same builder)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to get the private alias map from WriteOptions
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the Dummy class name as a key",
                aliasMap.containsKey(Dummy.class.getName()));
        assertEquals("Alias value should match the one supplied",
                "MyAlias", aliasMap.get(Dummy.class.getName()));
    }
}
