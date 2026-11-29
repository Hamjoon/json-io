package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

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

        // Assert: the alias map inside the built options contains the expected entries
        Map<String, String> aliasMap = options.getAliasMap();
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
