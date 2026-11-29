package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoAlways()}.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_19_SBDTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the show type info setting should be set to ALWAYS
        assertEquals("showTypeInfo should be set to ALWAYS",
                WriteOptions.ShowType.ALWAYS,
                options.getShowTypeInfo());
    }
}
