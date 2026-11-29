package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_STest {

    @Test
    public void testIntegerTypeLong() {
        // Build a ReadOptions instance with integerTypeLong() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeLong()
                .build();

        // Verify that the integer type has been set to Long
        // The ReadOptions class exposes the configured integer type via getIntegerType()
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be Long when integerTypeLong() is used",
                Long.class, options.getIntegerType());
    }
}
