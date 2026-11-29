package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_STest {

    @Test
    public void testFloatPointDouble() {
        // Build options without enabling the flag – it should be false by default
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("floatPointDouble should be false by default", defaultOptions.isFloatPointDoubleEnabled());

        // Enable the flag via the builder and verify the resulting options reflect it
        ReadOptions doubleOptions = new ReadOptionsBuilder()
                .floatPointDouble()
                .build();

        assertTrue("floatPointDouble should be true after calling floatPointDouble()", doubleOptions.isFloatPointDoubleEnabled());
    }
}
