package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build options with the flag enabled
        ReadOptions optsWithFlag = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Build options without the flag (default)
        ReadOptions optsWithoutFlag = new ReadOptionsBuilder()
                .build();

        // Use reflection to inspect the private field that stores the flag
        Field flagField = ReadOptions.class.getDeclaredField("returnAsJsonObjects");
        flagField.setAccessible(true);

        boolean flagValueWith = (Boolean) flagField.get(optsWithFlag);
        boolean flagValueWithout = (Boolean) flagField.get(optsWithoutFlag);

        // Verify that the flag is true when the builder method is called
        assertTrue("returnAsJsonObjects should be true when the builder method is invoked", flagValueWith);
        // Verify that the flag is false by default
        assertFalse("returnAsJsonObjects should be false by default", flagValueWithout);
    }
}
