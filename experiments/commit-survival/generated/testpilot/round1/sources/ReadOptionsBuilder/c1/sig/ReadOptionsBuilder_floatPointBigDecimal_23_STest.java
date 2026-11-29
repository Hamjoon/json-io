package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_STest {

    @Test
    public void testFloatPointBigDecimal() {
        // Verify the default behaviour (big‑decimal conversion disabled)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default floatPointBigDecimal should be false", defaultOptions.isFloatPointBigDecimal());

        // Enable the option via the builder method and verify the resulting ReadOptions
        ReadOptions enabledOptions = builder.floatPointBigDecimal().build();
        assertTrue("After calling floatPointBigDecimal() the option should be true", enabledOptions.isFloatPointBigDecimal());
    }
}
