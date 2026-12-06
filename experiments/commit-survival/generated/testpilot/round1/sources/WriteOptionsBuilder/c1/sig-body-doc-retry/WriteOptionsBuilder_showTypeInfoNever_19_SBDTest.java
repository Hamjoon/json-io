package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SBDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoNever();

        // Build the WriteOptions instance from the builder
        WriteOptions options = builder.build();

        // Assert that the options instance is not null
        assertNotNull("The internal WriteOptions instance should not be null", options);

        // Assert that the enum value is WriteOptions.ShowType.NEVER
        assertEquals("showTypeInfo should be set to NEVER after calling showTypeInfoNever()",
                WriteOptions.ShowType.NEVER, options.getShowTypeInfo());
    }
}
