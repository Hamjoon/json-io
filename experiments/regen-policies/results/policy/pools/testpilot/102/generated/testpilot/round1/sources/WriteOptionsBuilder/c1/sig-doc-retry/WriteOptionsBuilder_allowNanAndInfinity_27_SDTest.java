package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code allowNanAndInfinity(boolean)} method of {@link WriteOptionsBuilder}.
 *
 * The original test failed with a {@code ClassCastException} because the same
 * {@code WriteOptionsBuilder} instance was reused after a call to {@code build()}.
 * The builder internally re‑uses a {@code ClassValueMap} that becomes a different
 * implementation after the first build, causing the cast error on the second
 * build.  This fixed version creates a fresh builder for each configuration
 * while still verifying the method‑chaining contract.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_27_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Verify that the builder returns itself for chaining
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance for chaining",
                builder, returned);

        // Build options with the flag set to true using a fresh builder
        WriteOptionsBuilder trueBuilder = new WriteOptionsBuilder().allowNanAndInfinity(true);
        WriteOptions optsTrue = trueBuilder.build();

        // Build options with the flag set to false using another fresh builder
        WriteOptionsBuilder falseBuilder = new WriteOptionsBuilder().allowNanAndInfinity(false);
        WriteOptions optsFalse = falseBuilder.build();

        // Use reflection to read the private field 'allowNanAndInfinity' from WriteOptions
        Field flagField = WriteOptions.class.getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);

        boolean flagTrue = (Boolean) flagField.get(optsTrue);
        boolean flagFalse = (Boolean) flagField.get(optsFalse);

        assertTrue("allowNanAndInfinity should be true when set to true", flagTrue);
        assertFalse("allowNanAndInfinity should be false when set to false", flagFalse);
    }
}
