package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#floatPointDouble()}.
 */
public class ReadOptionsBuilder_floatPointDouble_23_STest {

    @Test
    public void testFloatPointDouble() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable the float‑point‑as‑double option
        ReadOptionsBuilder returned = builder.floatPointDouble();

        // Assert – the builder returns itself (fluent API)
        assertSame("floatPointDouble() should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        ReadOptions readOptions = builder.build();

        // Verify that the internal flag is set to true via its public accessor.
        assertTrue("The floatPointDouble flag should be true after calling floatPointDouble()",
                readOptions.isFloatPointDouble());
    }
}
