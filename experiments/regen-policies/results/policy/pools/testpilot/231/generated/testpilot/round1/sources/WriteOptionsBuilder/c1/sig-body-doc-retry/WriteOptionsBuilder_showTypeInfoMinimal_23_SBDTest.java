package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info output
        builder.showTypeInfoMinimal();

        // Build the options object that the builder configures
        WriteOptions options = builder.build();

        // Assert: the ShowType should be MINIMAL
        assertEquals(
                "showTypeInfo should be MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL,
                options.getShowTypeInfo()
        );
    }
}
