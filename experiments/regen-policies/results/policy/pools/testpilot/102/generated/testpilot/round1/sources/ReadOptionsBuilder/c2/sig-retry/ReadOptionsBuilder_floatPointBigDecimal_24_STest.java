package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_STest {

    @Test
    public void testFloatPointBigDecimal() {
        // Build options without enabling the flag – it should be false by default
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();

        // The flag is exposed via a public accessor; use it instead of reflection
        assertFalse("Default floatPointBigDecimal should be false",
                defaultOptions.isFloatPointBigDecimal());

        // Enable the flag via the builder method and verify it is true
        ReadOptionsBuilder enabledBuilder = new ReadOptionsBuilder();
        ReadOptions enabledOptions = enabledBuilder.floatPointBigDecimal().build();

        assertTrue("floatPointBigDecimal should be true after calling the builder method",
                enabledOptions.isFloatPointBigDecimal());
    }
}
