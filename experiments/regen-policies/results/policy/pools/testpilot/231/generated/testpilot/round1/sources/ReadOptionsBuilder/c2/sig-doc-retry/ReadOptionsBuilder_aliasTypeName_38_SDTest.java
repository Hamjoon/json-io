package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and register two aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("java.util.ArrayList", "list")
                .aliasTypeName("java.util.HashMap", "map");

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Retrieve the internal alias map via reflection (ReadOptions does not expose it publicly)
        Map<String, String> aliasMap = null;
        try {
            Field aliasMapField = ReadOptions.class.getDeclaredField("aliasMap");
            aliasMapField.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, String>) aliasMapField.get(options);
        } catch (NoSuchFieldException e) {
            fail("ReadOptions does not contain a field named 'aliasMap': " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'aliasMap' field: " + e);
        }

        // Assert: the alias map inside the built options contains the expected entries
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for ArrayList should be stored correctly",
                "java.util.ArrayList", aliasMap.get("list"));
        assertEquals("Alias for HashMap should be stored correctly",
                "java.util.HashMap", aliasMap.get("map"));

        // Additionally verify that the builder method returns the same builder instance for chaining
        ReadOptionsBuilder returnedBuilder = builder.aliasTypeName("java.lang.String", "str");
        assertSame("aliasTypeName should return the same builder instance for chaining",
                builder, returnedBuilder);
    }
}
