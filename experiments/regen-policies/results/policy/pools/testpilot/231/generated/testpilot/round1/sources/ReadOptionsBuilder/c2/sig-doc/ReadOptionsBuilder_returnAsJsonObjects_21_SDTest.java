package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJsonObjects flag and build the options
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Assert: the flag should be true after the call
        assertTrue("returnAsJsonObjects should be enabled", options.isReturnAsJsonObjects());

        // Additionally, verify that the default (without calling the method) would be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("returnAsJsonObjects should be disabled by default", defaultOptions.isReturnAsJsonObjects());
    }
}
