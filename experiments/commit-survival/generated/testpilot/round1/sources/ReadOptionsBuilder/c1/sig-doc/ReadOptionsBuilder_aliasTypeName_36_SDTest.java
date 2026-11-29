package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_SDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias for java.lang.String and capture the returned builder
        ReadOptionsBuilder returned = builder.aliasTypeName(String.class, "Str");

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Use reflection to locate the internal alias map (its exact name is not part of the public API)
        Map<?, ?> aliasMap = null;
        for (Field field : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                aliasMap = (Map<?, ?>) field.get(builder);
                break;
            }
        }

        // Verify that we actually found the map
        assertNotNull("Unable to locate the internal alias map in ReadOptionsBuilder", aliasMap);

        // Verify that the alias was stored correctly
        assertTrue("Alias map should contain the key \"Str\"", aliasMap.containsKey("Str"));
        assertEquals("Alias map should map \"Str\" to String.class", String.class, aliasMap.get("Str"));
    }
}
