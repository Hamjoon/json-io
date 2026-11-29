package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build options without calling returnAsJsonObjects() – the flag should be false by default
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default ReadOptions should not return JSON objects", defaultOptions.isReturnJsonObjects());

        // Build options with returnAsJsonObjects() – the flag should be true
        ReadOptions jsonObjectOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        assertTrue("ReadOptions should return JSON objects when returnAsJsonObjects() is called",
                jsonObjectOptions.isReturnJsonObjects());
    }
}
