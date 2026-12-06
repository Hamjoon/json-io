package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_36_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for a type
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeName(Integer.class, "intAlias");

        // Assert: the builder returns itself for fluent usage
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Retrieve the internal alias map (package‑private accessor via reflection if necessary)
        Map<String, Class<?>> aliasMap = options.getAliasMap();

        // Verify the alias map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias should map to the correct class", Integer.class, aliasMap.get("intAlias"));
    }
}
