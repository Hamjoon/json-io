package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_STest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Verify the default value (should be false)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();
        assertFalse("By default, returnAsNativeJsonObjects should be false",
                defaultOptions.isReturnAsNativeJsonObjects());

        // Enable the flag via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsNativeJsonObjects(); // enable the option
        ReadOptions options = builder.build();

        // Verify that the flag is now true
        assertTrue("After calling returnAsNativeJsonObjects(), the flag should be true",
                options.isReturnAsNativeJsonObjects());
    }
}
