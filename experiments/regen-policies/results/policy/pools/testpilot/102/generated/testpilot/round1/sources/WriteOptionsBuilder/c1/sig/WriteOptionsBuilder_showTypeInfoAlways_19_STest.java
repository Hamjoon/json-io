package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoAlways()} correctly configures the
 * {@link WriteOptions} instance to always include type information.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_19_STest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – enable the “always show type info” flag and build the options
        WriteOptions options = builder.showTypeInfoAlways()
                                      .build();

        // Assert – the resulting WriteOptions must have its ShowTypeInfo set to ALWAYS
        assertEquals(WriteOptions.ShowTypeInfo.ALWAYS,
                     options.getShowTypeInfo());
    }
}
