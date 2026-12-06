package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_STest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and define an alias for a type
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeName(Integer.class, "intAlias");

        // Assert: the builder returns itself for fluent usage
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Retrieve the internal alias map via reflection (the field is package‑private)
        Field aliasMapField;
        try {
            aliasMapField = ReadOptions.class.getDeclaredField("aliasMap");
        } catch (NoSuchFieldException e) {
            // Fallback to the name used in older versions of the library
            aliasMapField = ReadOptions.class.getDeclaredField("typeAliases");
        }
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(options);

        // Verify the alias map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias should map to the correct class", Integer.class, aliasMap.get("intAlias"));
    }
}
