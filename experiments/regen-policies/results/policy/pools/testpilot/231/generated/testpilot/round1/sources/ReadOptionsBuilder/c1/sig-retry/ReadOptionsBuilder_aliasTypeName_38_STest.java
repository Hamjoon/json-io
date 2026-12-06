package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias and capture the returned builder for fluency check
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "listAlias");

        // Build the final ReadOptions instance (not needed for alias verification,
        // but kept to ensure the builder can still produce a ReadOptions object)
        ReadOptions options = builder.build();

        // Assert: the builder returned by aliasTypeName is the same instance (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Assert: the alias map contains the expected mapping (alias -> fully qualified type name)
        // The alias map is stored in the builder, not exposed via ReadOptions.
        Map<String, String> aliasMap = builder.getAliasMap();
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the alias key 'listAlias'", aliasMap.containsKey("listAlias"));
        assertEquals("Alias should map to the correct type name",
                "java.util.ArrayList", aliasMap.get("listAlias"));
    }
}
