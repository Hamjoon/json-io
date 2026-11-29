package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a fresh builder with default settings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the returnAsJsonObjects option
        builder.returnAsJsonObjects();
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions reports the flag as true
        assertTrue("returnAsJsonObjects should be enabled", options.isReturnAsJsonObjects());

        // Additionally verify that other related flags remain at their defaults (false)
        assertFalse("returnAsNativeObjects should remain disabled", options.isReturnAsNativeObjects());
    }
}
