package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() throws Exception {
        // Build default options (no call to returnAsNativeJsonObjects)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();

        // Build options with returnAsNativeJsonObjects enabled
        ReadOptions nativeOptions = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();

        // Use reflection to inspect the private flag inside ReadOptions
        Field flagField = ReadOptions.class.getDeclaredField("returnAsNativeJsonObjects");
        flagField.setAccessible(true);

        // Verify the default is false
        assertFalse("Default ReadOptions should not return native JSON objects",
                (Boolean) flagField.get(defaultOptions));

        // Verify the flag is true when the builder method is used
        assertTrue("ReadOptions built with returnAsNativeJsonObjects() should have the flag set",
                (Boolean) flagField.get(nativeOptions));
    }
}
