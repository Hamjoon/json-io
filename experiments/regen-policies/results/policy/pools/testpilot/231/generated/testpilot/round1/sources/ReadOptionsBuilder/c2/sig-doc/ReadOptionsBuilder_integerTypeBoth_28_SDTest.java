package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Build a default ReadOptions instance – it should NOT be set to BOTH
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();
        assertNotEquals("Default integer type should not be BOTH",
                ReadOptions.IntegerType.BOTH, defaultOptions.getIntegerType());

        // Now configure the builder to use BOTH integer types
        ReadOptionsBuilder bothBuilder = new ReadOptionsBuilder();
        bothBuilder.integerTypeBoth();               // the method under test
        ReadOptions bothOptions = bothBuilder.build();

        // Verify that the integer type is correctly set to BOTH
        assertEquals("integerTypeBoth() should configure integer type to BOTH",
                ReadOptions.IntegerType.BOTH, bothOptions.getIntegerType());
    }
}
