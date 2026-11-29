package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

// com.cedarsoftware.io.WriteOptionsBuilder
// public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias)
public class WriteOptionsBuilder_aliasTypeName_18_STest {

    // Simple dummy class used for alias registration
    private static class Dummy {}

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and register an alias for Dummy.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String expectedAlias = "MyDummyAlias";

        // Act: add the alias and build the WriteOptions instance
        builder.aliasTypeName(Dummy.class, expectedAlias);
        WriteOptions options = builder.build();

        // Assert: the alias can be retrieved from the options in both directions
        assertEquals("Alias should be stored for the class",
                expectedAlias, options.getAliasForClass(Dummy.class));

        assertEquals("Class should be resolvable from the alias",
                Dummy.class, options.getClassForAlias(expectedAlias));
    }
}
