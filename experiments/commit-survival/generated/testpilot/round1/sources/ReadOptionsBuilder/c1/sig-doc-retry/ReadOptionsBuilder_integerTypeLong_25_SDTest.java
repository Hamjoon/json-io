package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SDTest {

    @Test
    public void testIntegerTypeLong() {
        // Build a ReadOptions instance with integerTypeLong() explicitly invoked
        ReadOptions options = new ReadOptionsBuilder()
                                    .integerTypeLong()
                                    .build();

        // Verify that the integer type configured in the resulting ReadOptions is Long.class
        assertEquals("integerTypeLong() should configure the integer type to Long",
                     Long.class, options.getIntegerClass());
    }
}
