package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Create a builder with default settings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify the default integer type is NOT BOTH (it is LONG by default in json‑io)
        ReadOptions defaultOptions = builder.build();
        assertNotEquals(ReadOptions.IntegerType.BOTH, defaultOptions.getIntegerType());

        // Apply the integerTypeBoth() configuration
        builder.integerTypeBoth();

        // Build the options again and verify the integer type is now BOTH
        ReadOptions bothOptions = builder.build();
        assertEquals(ReadOptions.IntegerType.BOTH, bothOptions.getIntegerType());
    }
}
