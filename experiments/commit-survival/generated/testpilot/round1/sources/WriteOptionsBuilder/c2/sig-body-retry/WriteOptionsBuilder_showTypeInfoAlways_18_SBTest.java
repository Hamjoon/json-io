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

        // Act: enable always showing type information
        builder.showTypeInfoAlways();

        // Build the options object
        WriteOptions options = builder.build();

        // Assert: the showTypeInfo field should be set to ALWAYS
        assertEquals("showTypeInfo should be ALWAYS after calling showTypeInfoAlways()",
                WriteOptions.ShowType.ALWAYS,
                options.getShowTypeInfo());
    }
}
