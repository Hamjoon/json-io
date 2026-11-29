package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_STest {

    @Test
    public void testIntegerTypeBoth() {
        // Build a ReadOptions instance with integerTypeBoth() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();

        // Verify that the integer type handling is set to BOTH
        assertEquals("integerTypeBoth() should configure the integer type to BOTH",
                ReadOptions.IntegerType.BOTH,
                options.getIntegerType());

        // Also verify that calling another integer‑type method afterwards does NOT override the BOTH setting
        ReadOptions overridden = new ReadOptionsBuilder()
                .integerTypeInt()      // set to INT first
                .integerTypeBoth()     // then set to BOTH
                .build();

        assertEquals("The last call to integerTypeBoth() must win and leave the type as BOTH",
                ReadOptions.IntegerType.BOTH,
                overridden.getIntegerType());
    }
}
