package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_21_SBTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Build the WriteOptions instance (the public API for obtaining the configured options)
        WriteOptions options = builder.build();

        // Assert: the enum value must be ALWAYS
        assertEquals(WriteOptions.ShowType.ALWAYS, options.getShowTypeInfo());
    }
}
