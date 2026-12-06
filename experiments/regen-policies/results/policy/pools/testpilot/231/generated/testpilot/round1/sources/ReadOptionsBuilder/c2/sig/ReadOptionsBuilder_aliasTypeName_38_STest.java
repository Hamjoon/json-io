package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

public class ReadOptionsBuilder_aliasTypeName_38_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: define a real type name and an alias that will be used in JSON
        String typeName = "java.util.ArrayList";
        String alias = "list";

        // Act: create a builder, register the alias, and build the ReadOptions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(typeName, alias);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions contains the alias mapping
        assertNotNull("ReadOptions should not be null", options);
        Map<String, String> aliasMap = options.getTypeAliases();
        assertNotNull("Alias map should be initialized", aliasMap);
        assertEquals("Alias should map to the correct type name", typeName, aliasMap.get(alias));

        // Additional sanity check: the map should not contain unrelated keys
        assertFalse("Alias map should not contain unrelated keys", aliasMap.containsKey("nonexistent"));
    }
}
