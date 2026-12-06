package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptions.Integers;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SBTest {

    @Test
    public void testIntegerTypeBoth() {
        // Create a fresh builder and verify the default integer type is not BOTH
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertNotEquals(Integers.BOTH, defaultOptions.getIntegerType());

        // Apply the integerTypeBoth() configuration
        ReadOptions options = builder.integerTypeBoth().build();

        // Verify that the integer type has been set to BOTH
        assertEquals(Integers.BOTH, options.getIntegerType());

        // Also verify the fluent API returns the same builder instance
        assertSame(builder, builder.integerTypeBoth());
    }
}
