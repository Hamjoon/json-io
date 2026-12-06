package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a class that is guaranteed to exist on the classpath.
        // The original test used a non‑existent class (com.example.MyClass) which caused
        // WriteOptionsBuilder.aliasTypeName to throw an IllegalArgumentException.
        String typeName = "java.util.ArrayList";
        String alias = "MyArrayListAlias";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert – the method should return the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to locate the internal map that stores type‑alias pairs.
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first Map field is likely the alias map.
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("Could not locate a Map field inside WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);

        // Verify that the alias was recorded correctly.
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey(typeName));
        assertEquals("Alias value should match the one supplied to aliasTypeName", alias, aliasMap.get(typeName));
    }
}
