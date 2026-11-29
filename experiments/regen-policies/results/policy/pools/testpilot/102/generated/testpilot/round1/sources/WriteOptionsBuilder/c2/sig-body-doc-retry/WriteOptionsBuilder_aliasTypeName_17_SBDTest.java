package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a real class that is guaranteed to be on the classpath.
        // The original test used a non‑existent class (com.example.Foo) which caused
        // WriteOptionsBuilder.aliasTypeName to throw an IllegalArgumentException.
        String realClassName = "java.util.Date";
        String alias = "D";

        // Act: add an alias and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.aliasTypeName(realClassName, alias);

        // Assert: the returned builder should be the same instance (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to locate the internal map that stores type aliases.
        // The field name is not part of the public API, so we search for a Map<String,String>.
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the map should have generic types of String, String.
                // Since generic types are erased at runtime, we accept the first Map field.
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal alias map field in WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);
        assertNotNull("Alias map should not be null after aliasTypeName call", aliasMap);

        // Verify that the alias was correctly stored.
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey(realClassName));
        assertEquals("Alias map should map the type name to the provided alias",
                alias, aliasMap.get(realClassName));
    }
}
