package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_STest {

    @Test
    public void testFloatPointBigDecimal() {
        // Verify the default behaviour (floating‑point numbers are NOT parsed as BigDecimal)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default floatPointBigDecimal should be false",
                defaultOptions.isFloatPointBigDecimalEnabled());

        // Enable the floatPointBigDecimal flag via the builder
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // The flag must now be true
        assertTrue("floatPointBigDecimal should be true after calling the method",
                options.isFloatPointBigDecimalEnabled());
    }
}
