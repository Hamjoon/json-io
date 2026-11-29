package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_STest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and define an alias for a fully‑qualified type name
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("com.example.Foo", "FooAlias");

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal alias map (no public getter in this version)
        Field aliasMapField = WriteOptions.class.getDeclaredField("aliasMap");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert: the alias map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for com.example.Foo should be FooAlias",
                "FooAlias", aliasMap.get("com.example.Foo"));
        // Also verify that no other entries are present
        assertEquals("Alias map should contain exactly one entry",
                1, aliasMap.size());
    }
}
