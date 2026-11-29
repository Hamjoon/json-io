package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Create a fresh builder – by default the integer type is not BOTH
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify the default integer type is something other than BOTH (e.g., LONG)
        ReadOptions defaultOptions = builder.build();
        assertNotEquals("Default integer type should not be BOTH",
                ReadOptions.IntegerType.BOTH, defaultOptions.getIntegerType());

        // Apply the integerTypeBoth() configuration and build the options again
        ReadOptions bothOptions = builder.integerTypeBoth().build();

        // The integer type should now be BOTH
        assertEquals("integerTypeBoth() should set integer type to BOTH",
                ReadOptions.IntegerType.BOTH, bothOptions.getIntegerType());
    }
}
