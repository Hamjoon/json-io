package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.IntegerType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Create a fresh builder – by default the integer type is not BOTH
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify the default integer type is something other than BOTH (e.g., LONG)
        assertNotEquals("Default integer type should not be BOTH",
                IntegerType.BOTH, builder.getIntegerType());

        // Apply the integerTypeBoth() configuration
        builder.integerTypeBoth();

        // The integer type should now be BOTH
        assertEquals("integerTypeBoth() should set integer type to BOTH",
                IntegerType.BOTH, builder.getIntegerType());
    }
}
