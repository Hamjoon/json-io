package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_22_SDTest {

    @Test
    public void testFloatPointDouble() {
        // Verify the default behaviour (the builder defaults to double)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default ReadOptions should have floatPointDouble == true",
                defaultOptions.isFloatPointDouble());

        // Explicitly invoke floatPointDouble() and verify the flag is still true
        ReadOptions doubleOptions = new ReadOptionsBuilder()
                .floatPointDouble()
                .build();
        assertTrue("floatPointDouble() should set floatPointDouble == true",
                doubleOptions.isFloatPointDouble());
    }
}
