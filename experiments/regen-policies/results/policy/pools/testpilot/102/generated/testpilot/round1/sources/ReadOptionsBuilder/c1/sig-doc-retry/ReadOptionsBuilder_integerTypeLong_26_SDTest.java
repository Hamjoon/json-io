package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SDTest {

    @Test
    public void testIntegerTypeLong() {
        // Build a ReadOptions instance with integerTypeLong() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeLong()
                .build();

        // Verify that the integer type is set to Long.class
        // In the current json‑io version the getter is named getIntegerClass()
        assertEquals("integerTypeLong() should configure the integer type to Long",
                Long.class, options.getIntegerClass());
    }
}
