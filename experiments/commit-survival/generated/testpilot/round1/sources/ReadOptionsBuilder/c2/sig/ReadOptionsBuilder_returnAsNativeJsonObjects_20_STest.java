package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_STest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the native JSON objects flag
        builder.returnAsNativeJsonObjects();
        ReadOptions options = builder.build();

        // Assert: the flag should be true in the resulting ReadOptions
        // The ReadOptions class exposes the flag via the isReturnAsNativeJsonObjects() method.
        assertTrue("returnAsNativeJsonObjects flag should be true after calling the builder method",
                options.isReturnAsNativeJsonObjects());

        // Additionally verify that the default (without calling the method) would be false.
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default ReadOptions should have returnAsNativeJsonObjects flag set to false",
                defaultOptions.isReturnAsNativeJsonObjects());
    }
}
