package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_STest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a fresh builder – by default the flag should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJsonObjects option
        builder.returnAsJsonObjects();
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must report the flag as true
        assertTrue("returnAsJsonObjects should be enabled after calling the method",
                options.isReturnAsJsonObjects());

        // Additionally verify that the default (before calling) is false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("returnAsJsonObjects should be disabled by default",
                defaultOptions.isReturnAsJsonObjects());
    }
}
