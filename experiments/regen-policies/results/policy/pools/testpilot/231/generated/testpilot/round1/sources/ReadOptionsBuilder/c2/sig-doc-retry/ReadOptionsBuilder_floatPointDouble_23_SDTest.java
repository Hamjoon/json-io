package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SDTest {

    @Test
    public void testFloatPointDouble() {
        // Create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call the method under test and verify it returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.floatPointDouble();
        assertSame("floatPointDouble() should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the flag is set to true
        ReadOptions options = builder.build();
        assertTrue("floatPointDouble flag should be true after calling floatPointDouble()", options.isFloatPointDouble());
    }
}
