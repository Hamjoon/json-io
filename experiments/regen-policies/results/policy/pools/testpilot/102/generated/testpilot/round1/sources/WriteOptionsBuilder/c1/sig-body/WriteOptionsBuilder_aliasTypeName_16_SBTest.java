package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_16_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and define an alias for a known class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = String.class;
        String alias = "myStringAlias";

        // Act: register the alias
        builder.aliasTypeName(targetClass, alias);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Use reflection again to obtain the alias map from WriteOptions
        Field aliasMapField = writeOptions.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(writeOptions);

        // Assert: the map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the target class name",
                aliasMap.containsKey(targetClass.getName()));
        assertEquals("Alias value should match the one supplied",
                alias, aliasMap.get(targetClass.getName()));
    }
}
