package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_22_SDTest {

    @Test
    public void testFloatPointDouble() {
        // By default the builder should produce options with floating‑point handling set to double
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default ReadOptions should have floatPointDouble enabled",
                defaultOptions.isFloatPointDoubleEnabled());

        // Explicitly calling floatPointDouble() must also result in the same setting
        ReadOptions explicitOptions = new ReadOptionsBuilder()
                                          .floatPointDouble()
                                          .build();
        assertTrue("Explicit floatPointDouble() should enable floatPointDouble",
                explicitOptions.isFloatPointDoubleEnabled());

        // Ensure that the builder returns itself for method‑chaining (fluent API)
        ReadOptionsBuilder returnedBuilder = new ReadOptionsBuilder().floatPointDouble();
        assertNotNull("floatPointDouble() should return a non‑null builder", returnedBuilder);
        assertSame("floatPointDouble() should return the same builder instance for chaining",
                   returnedBuilder, returnedBuilder.floatPointDouble());
    }
}
