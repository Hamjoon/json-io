package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_SBTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange: create a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoNever();

        // Build the options to inspect the internal state
        WriteOptions options = builder.build();

        // Assert: the showTypeInfo field should be set to NEVER
        // The WriteOptions class exposes the configured value via a getter.
        assertEquals(WriteOptions.ShowType.NEVER, options.getShowTypeInfo());
    }
}
