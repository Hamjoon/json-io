package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for a fully‑qualified type name
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String originalType = "com.example.Foo";
        String alias = "FooAlias";

        // Act: add the alias and build the ReadOptions instance
        builder.aliasTypeName(originalType, alias);
        ReadOptions options = builder.build();

        // Assert: retrieve the alias map via reflection (ReadOptions does not expose it directly)
        Map<String, String> aliasMap = null;
        try {
            Field field = options.getClass().getDeclaredField("aliasMap");
            field.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, String>) field.get(options);
        } catch (Exception e) {
            fail("Failed to access aliasMap via reflection: " + e);
        }

        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the original type name", aliasMap.containsKey(originalType));
        assertEquals("Alias value should match the one supplied", alias, aliasMap.get(originalType));
    }
}
