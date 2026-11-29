package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SBDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BOTH floating‑point handling and build the options object
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: the resulting options must indicate the BOTH decimal type
        assertNotNull("ReadOptions should not be null", options);
        // The ReadOptions class exposes the decimal type as a package‑private field.
        // Since this test resides in the same package, we can access it directly.
        assertEquals("Decimal type should be BOTH after calling floatPointBoth()",
                ReadOptions.Decimals.BOTH,
                options.decimalType);
    }
}
