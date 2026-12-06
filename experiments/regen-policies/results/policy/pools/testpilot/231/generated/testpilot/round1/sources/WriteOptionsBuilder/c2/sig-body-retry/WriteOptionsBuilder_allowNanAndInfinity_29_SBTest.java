package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Arrange: create a builder and enable the nan/infinity option
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.allowNanAndInfinity(true);

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the option should be enabled.
        // WriteOptions exposes this via the public getter isAllowNanAndInfinity().
        assertTrue("allowNanAndInfinity should be true after calling allowNanAndInfinity(true)",
                options.isAllowNanAndInfinity());
    }
}
