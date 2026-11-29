package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    // Simple class used for aliasing
    private static class SampleClass {
        public int value = 42;
    }

    @Test
    public void testAliasTypeName() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – register an alias and build the options
        ReadOptionsBuilder returnedBuilder = builder.aliasTypeName(SampleClass.class, "SampleAlias");
        ReadOptions options = builder.build();

        // Assert – the builder should be returned for chaining
        assertSame("aliasTypeName should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Assert – the alias map inside the built ReadOptions must contain the mapping
        assertNotNull("ReadOptions should contain a non‑null alias map", options.getAliasMap());
        assertTrue("Alias map should contain the registered alias",
                options.getAliasMap().containsKey("SampleAlias"));
        assertEquals("Alias should map to the correct class",
                SampleClass.class,
                options.getAliasMap().get("SampleAlias"));
    }
}
