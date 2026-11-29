package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    // Simple dummy class used for alias registration
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and register an alias for Dummy.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(Dummy.class, "dummyAlias");

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal alias map contains the expected entry.
        // The alias map is a private field named "typeAliases" inside ReadOptions.
        Field aliasField = ReadOptions.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasField.get(options);

        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the registered alias",
                aliasMap.containsKey("dummyAlias"));
        assertEquals("Alias should map to the correct class",
                Dummy.class, aliasMap.get("dummyAlias"));
    }
}
