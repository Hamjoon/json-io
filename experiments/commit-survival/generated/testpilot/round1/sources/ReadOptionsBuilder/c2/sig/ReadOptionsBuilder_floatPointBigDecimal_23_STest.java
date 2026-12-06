package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_STest {

    @Test
    public void testFloatPointBigDecimal() {
        // Verify the default behaviour (floating‑point numbers are NOT parsed as BigDecimal)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();
        assertFalse("By default floatPointBigDecimal should be false", defaultOptions.isFloatPointBigDecimal());

        // Enable the floatPointBigDecimal flag via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.floatPointBigDecimal().build();

        // The flag must now be true
        assertTrue("floatPointBigDecimal should be true after calling the method", options.isFloatPointBigDecimal());
    }
}
