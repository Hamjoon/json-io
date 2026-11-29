package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code forceMapOutputAsTwoArrays(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the internal {@code forceMapOutputAsTwoArrays} flag in the
 * resulting {@link WriteOptions} instance reflects the value supplied to the builder.
 */
public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // ----- test with true -------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.forceMapOutputAsTwoArrays(true);
        // Build the options object (the actual type is WriteOptions)
        Object optionsTrue = builderTrue.build();

        // Use reflection to read the private flag from WriteOptions
        Field flagFieldTrue = optionsTrue.getClass()
                                         .getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldTrue.setAccessible(true);
        Boolean flagValueTrue = (Boolean) flagFieldTrue.get(optionsTrue);
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", flagValueTrue);

        // ----- test with false ------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.forceMapOutputAsTwoArrays(false);
        Object optionsFalse = builderFalse.build();

        Field flagFieldFalse = optionsFalse.getClass()
                                           .getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldFalse.setAccessible(true);
        Boolean flagValueFalse = (Boolean) flagFieldFalse.get(optionsFalse);
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", flagValueFalse);
    }
}
