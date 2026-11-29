package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_SBTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Build the options object to inspect its state
        WriteOptions options = builder.build();

        // Use the public accessor instead of reflection
        WriteOptions.ShowType actual = options.getShowTypeInfo();

        // Assert: the field must be set to ALWAYS
        assertEquals(
                "showTypeInfo should be set to ALWAYS after calling showTypeInfoAlways()",
                WriteOptions.ShowType.ALWAYS,
                actual
        );
    }
}
