package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoAlways()} correctly configures the
 * {@link WriteOptions} instance to always include type information.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_21_SDTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: enable the "always show type info" option
        builder.showTypeInfoAlways();

        // Build the immutable options object
        WriteOptions options = builder.build();

        // Assert: the resulting options must have the TypeInfo set to ALWAYS
        assertEquals(WriteOptions.TypeInfo.ALWAYS, options.getTypeInfo());
    }
}
