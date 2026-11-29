package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build default options – the flag should be false
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();

        // Build options with returnAsJsonObjects() – the flag should be true
        ReadOptions jsonOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // The internal flag name in ReadOptions is "returnJsonObjects".
        // Use reflection so the test works even if the class does not expose a public getter.
        Field flagField = ReadOptions.class.getDeclaredField("returnJsonObjects");
        flagField.setAccessible(true);

        // Verify default is false
        assertEquals(Boolean.FALSE, flagField.get(defaultOpts));

        // Verify the builder method switched it to true
        assertEquals(Boolean.TRUE, flagField.get(jsonOpts));
    }
}
