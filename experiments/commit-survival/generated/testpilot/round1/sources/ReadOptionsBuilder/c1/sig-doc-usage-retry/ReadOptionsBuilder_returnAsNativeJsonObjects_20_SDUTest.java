package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Build default options (no call to returnAsNativeJsonObjects)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();

        // Build options with returnAsNativeJsonObjects enabled
        ReadOptions nativeOptions = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();

        // Verify the default is false
        assertFalse("Default ReadOptions should not return native JSON objects",
                defaultOptions.isReturnAsNativeJsonObjects());

        // Verify the flag is true when the builder method is used
        assertTrue("ReadOptions built with returnAsNativeJsonObjects() should have the flag set",
                nativeOptions.isReturnAsNativeJsonObjects());
    }
}
