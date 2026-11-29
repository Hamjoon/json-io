package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // Verify default behavior (should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default, returnAsJavaObjects should be false", defaultOptions.isReturnAsJavaObjects());

        // Apply the returnAsJavaObjects setting
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJavaObjects(); // enable the flag

        // Build the options and verify the flag is now true
        ReadOptions options = builder.build();
        assertTrue("After calling returnAsJavaObjects(), the flag should be true", options.isReturnAsJavaObjects());

        // Verify method chaining works (return value should be the same builder instance)
        ReadOptionsBuilder chained = new ReadOptionsBuilder();
        ReadOptionsBuilder result = chained.returnAsJavaObjects();
        assertSame("returnAsJavaObjects() should return the same builder instance for chaining", chained, result);
    }
}
