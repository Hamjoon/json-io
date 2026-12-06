package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a builder with default settings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the native JSON objects flag and build the options
        builder.returnAsNativeJsonObjects();
        ReadOptions options = builder.build();

        // Assert: the flag should be true, while the default (before calling) is false
        // The ReadOptions class exposes the flag via getReturnAsNativeJsonObjects()
        assertTrue("returnAsNativeJsonObjects should be enabled",
                options.getReturnAsNativeJsonObjects());
    }
}
