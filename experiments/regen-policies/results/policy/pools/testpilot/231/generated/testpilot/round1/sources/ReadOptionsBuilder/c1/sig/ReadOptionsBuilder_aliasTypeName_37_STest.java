package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class ReadOptionsBuilder_aliasTypeName_37_STest {

    // Simple dummy class used for aliasing
    public static class Dummy {}

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for Dummy.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "dummyAlias";

        // Act: register the alias and build the ReadOptions
        builder.aliasTypeName(Dummy.class, alias);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must contain the alias mapping
        Map<String, Class<?>> aliasMap = options.getAliasMap();
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the defined alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class", Dummy.class, aliasMap.get(alias));
    }
}
