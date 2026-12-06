package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    // Simple class used for aliasing
    public static class SampleClass {
        public int value = 42;
    }

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and register an alias for SampleClass
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "MySample";

        // Act: add the alias and build the ReadOptions
        builder.aliasTypeName(SampleClass.class, alias);
        ReadOptions options = builder.build();

        // Assert: the alias map contains the expected entry
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("Alias map should be initialized", options.getAliasMap());
        assertEquals("Alias should map to the correct class",
                SampleClass.class,
                options.getAliasMap().get(alias));
    }
}
