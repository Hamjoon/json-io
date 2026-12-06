package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_SDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Build a ReadOptions instance with integerTypeBoth() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();

        // Verify that the ReadOptions instance is not null
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to obtain the integer‑type setting without depending on the exact
        // API (enum location or getter name) of the library version being compiled against.
        Object integerType = options.getClass()
                                    .getMethod("getIntegerType")
                                    .invoke(options);

        assertNotNull("Integer type should be set", integerType);
        // The enum's name for the BOTH setting is expected to be "BOTH"
        assertEquals("Integer type should be BOTH when integerTypeBoth() is used",
                     "BOTH",
                     integerType.toString());
    }
}
