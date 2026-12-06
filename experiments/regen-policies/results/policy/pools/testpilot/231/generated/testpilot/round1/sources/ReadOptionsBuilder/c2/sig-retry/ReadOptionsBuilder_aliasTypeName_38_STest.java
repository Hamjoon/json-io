package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.lang.reflect.Field;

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

        // Assert: the resulting ReadOptions contains the alias mapping.
        // The ReadOptions class does not expose a public accessor for the alias map,
        // so we obtain it via reflection.
        assertNotNull("ReadOptions should not be null", options);

        Map<String, String> aliasMap = null;
        try {
            Field field = options.getClass().getDeclaredField("typeAliases");
            field.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, String>) field.get(options);
        } catch (Exception e) {
            fail("Unable to access typeAliases field via reflection: " + e);
        }

        assertNotNull("Alias map should be initialized", aliasMap);
        assertEquals("Alias should map to the correct type name", typeName, aliasMap.get(alias));

        // Additional sanity check: the map should not contain unrelated keys
        assertFalse("Alias map should not contain unrelated keys", aliasMap.containsKey("nonexistent"));
    }
}
