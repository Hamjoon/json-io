package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Build a ReadOptions instance with integerTypeBoth() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();

        // Verify that the integer type handling is set to BOTH (Long or BigInteger as needed)
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be BOTH when integerTypeBoth() is used",
                ReadOptions.IntegerType.BOTH,
                options.getIntegerType());
    }
}
