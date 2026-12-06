package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    // Simple class used for aliasing
    private static class DummyClass {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(DummyClass.class, "dummy-alias");

        // Assert that the builder returns itself (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Build the ReadOptions instance and obtain the internal alias map via its public accessor
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getTypeAliases();

        // Verify that the alias was stored correctly
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the DummyClass name as a key",
                aliasMap.containsKey(DummyClass.class.getName()));
        assertEquals("Alias map should map the class name to the provided alias",
                "dummy-alias", aliasMap.get(DummyClass.class.getName()));
    }
}
